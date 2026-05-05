package com.movieticket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.common.BusinessException;
import com.movieticket.common.PageResult;
import com.movieticket.dto.CreateOrderDTO;
import com.movieticket.entity.*;
import com.movieticket.mapper.*;
import com.movieticket.service.OrderService;
import com.movieticket.service.SeatService;
import com.movieticket.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderSeatMapper orderSeatMapper;
    private final ScheduleMapper scheduleMapper;
    private final MovieMapper movieMapper;
    private final HallMapper hallMapper;
    private final SeatMapper seatMapper;
    private final UserMapper userMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final SeatService seatService;

    @Value("${order.pay-timeout}")
    private int payTimeout;

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, CreateOrderDTO dto) {
        Schedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        if (schedule == null || schedule.getStatus() != 1) {
            throw new BusinessException("排片不存在或已取消");
        }

        if (schedule.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("该场次已开始，无法购票");
        }

        if (!seatService.areSeatsAvailable(dto.getScheduleId(), dto.getSeatIds())) {
            throw new BusinessException("部分座位已售出或已被锁定");
        }

        if (!seatService.lockSeats(dto.getScheduleId(), dto.getSeatIds(), userId.toString())) {
            throw new BusinessException("部分座位已被其他人选择");
        }

        BigDecimal totalAmount = schedule.getPrice().multiply(BigDecimal.valueOf(dto.getSeatIds().size()));
        BigDecimal discountAmount = BigDecimal.ZERO;

        if (dto.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(dto.getCouponId());
            if (userCoupon == null || !userCoupon.getUserId().equals(userId) || userCoupon.getStatus() != 0) {
                throw new BusinessException("优惠券不可用");
            }
            CouponTemplate template = couponTemplateMapper.selectById(userCoupon.getTemplateId());
            if (template == null || template.getStatus() != 1 ||
                    template.getValidEnd().isBefore(LocalDateTime.now())) {
                throw new BusinessException("优惠券已过期");
            }
            if (totalAmount.compareTo(template.getMinAmount()) < 0) {
                throw new BusinessException("未达到优惠券使用门槛");
            }
            discountAmount = calculateDiscount(template, totalAmount);
        }

        BigDecimal payAmount = totalAmount.subtract(discountAmount);

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setScheduleId(dto.getScheduleId());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setStatus(0);
        order.setCouponId(dto.getCouponId());
        order.setTicketCode(generateTicketCode());
        order.setExpireTime(LocalDateTime.now().plusSeconds(payTimeout));
        this.save(order);

        List<OrderSeat> orderSeats = new ArrayList<>();
        for (Long seatId : dto.getSeatIds()) {
            Seat seat = seatMapper.selectById(seatId);
            OrderSeat os = new OrderSeat();
            os.setOrderId(order.getId());
            os.setScheduleId(dto.getScheduleId());
            os.setSeatId(seatId);
            os.setSeatInfo(seat.getRowNum() + "排" + seat.getColNum() + "座");
            os.setStatus(0);
            orderSeats.add(os);
        }
        for (OrderSeat os : orderSeats) {
            orderSeatMapper.insert(os);
        }

        return getOrderDetail(userId, order.getId());
    }

    @Override
    @Transactional
    public boolean payOrder(Long userId, Long orderId, Integer payType) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常");
        }
        if (order.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("订单已过期");
        }

        User user = userMapper.selectById(userId);
        if (payType == 1) {
            if (user.getBalance().compareTo(order.getPayAmount()) < 0) {
                throw new BusinessException("余额不足");
            }
            user.setBalance(user.getBalance().subtract(order.getPayAmount()));
            userMapper.updateById(user);
        }

        order.setStatus(1);
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        if (order.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(order.getCouponId());
            userCoupon.setStatus(1);
            userCoupon.setUseTime(LocalDateTime.now());
            userCoupon.setOrderId(orderId);
            userCouponMapper.updateById(userCoupon);
        }

        return true;
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常，无法取消");
        }

        order.setStatus(2);
        orderMapper.updateById(order);

        List<OrderSeat> orderSeats = orderSeatMapper.selectList(
                new LambdaQueryWrapper<OrderSeat>().eq(OrderSeat::getOrderId, orderId));
        List<Long> seatIds = orderSeats.stream().map(OrderSeat::getSeatId).collect(Collectors.toList());
        seatService.unlockSeats(order.getScheduleId(), seatIds, userId.toString());

        return true;
    }

    @Override
    public PageResult<OrderVO> getUserOrders(Long userId, int page, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        Page<Order> orderPage = this.page(new Page<>(page, size), wrapper);

        List<OrderVO> voList = orderPage.getRecords().stream()
                .map(order -> buildOrderVO(order))
                .collect(Collectors.toList());

        return PageResult.of(orderPage.getTotal(), orderPage.getCurrent(), orderPage.getSize(), voList);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该订单");
        }
        return buildOrderVO(order);
    }

    @Override
    @Transactional
    public void cancelExpiredOrders() {
        List<Order> expiredOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 0)
                        .lt(Order::getExpireTime, LocalDateTime.now()));

        for (Order order : expiredOrders) {
            order.setStatus(2);
            orderMapper.updateById(order);

            List<OrderSeat> orderSeats = orderSeatMapper.selectList(
                    new LambdaQueryWrapper<OrderSeat>().eq(OrderSeat::getOrderId, order.getId()));
            List<Long> seatIds = orderSeats.stream().map(OrderSeat::getSeatId).collect(Collectors.toList());
            seatService.unlockSeats(order.getScheduleId(), seatIds, order.getUserId().toString());
        }
    }

    private OrderVO buildOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setScheduleId(order.getScheduleId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setStatus(order.getStatus());
        vo.setPayType(order.getPayType());
        vo.setPayTime(order.getPayTime());
        vo.setTicketCode(order.getTicketCode());
        vo.setExpireTime(order.getExpireTime());
        vo.setCreatedAt(order.getCreatedAt());

        Schedule schedule = scheduleMapper.selectById(order.getScheduleId());
        if (schedule != null) {
            Movie movie = movieMapper.selectById(schedule.getMovieId());
            Hall hall = hallMapper.selectById(schedule.getHallId());
            vo.setMovieTitle(movie != null ? movie.getTitle() : "");
            vo.setHallName(hall != null ? hall.getName() : "");
            vo.setStartTime(schedule.getStartTime());
            vo.setEndTime(schedule.getEndTime());
        }

        List<OrderSeat> orderSeats = orderSeatMapper.selectList(
                new LambdaQueryWrapper<OrderSeat>().eq(OrderSeat::getOrderId, order.getId()));
        vo.setSeatInfos(orderSeats.stream().map(OrderSeat::getSeatInfo).collect(Collectors.toList()));

        return vo;
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                String.format("%04d", new Random().nextInt(10000));
    }

    private String generateTicketCode() {
        return "T" + System.currentTimeMillis() % 1000000000 +
                String.format("%03d", new Random().nextInt(1000));
    }

    private BigDecimal calculateDiscount(CouponTemplate template, BigDecimal totalAmount) {
        return switch (template.getType()) {
            case 1 -> template.getValue();
            case 2 -> {
                BigDecimal discount = totalAmount.multiply(template.getValue())
                        .divide(BigDecimal.valueOf(10));
                yield template.getMaxDiscount() != null && discount.compareTo(template.getMaxDiscount()) > 0
                        ? template.getMaxDiscount() : discount;
            }
            case 3 -> template.getValue();
            default -> BigDecimal.ZERO;
        };
    }
}
