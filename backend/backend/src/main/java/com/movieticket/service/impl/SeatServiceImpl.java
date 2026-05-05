package com.movieticket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movieticket.common.BusinessException;
import com.movieticket.entity.Hall;
import com.movieticket.entity.OrderSeat;
import com.movieticket.entity.Schedule;
import com.movieticket.entity.Seat;
import com.movieticket.mapper.HallMapper;
import com.movieticket.mapper.OrderSeatMapper;
import com.movieticket.mapper.ScheduleMapper;
import com.movieticket.mapper.SeatMapper;
import com.movieticket.service.SeatService;
import com.movieticket.vo.SeatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatMapper seatMapper;
    private final HallMapper hallMapper;
    private final ScheduleMapper scheduleMapper;
    private final OrderSeatMapper orderSeatMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${seat.lock.timeout}")
    private int lockTimeout;

    @Override
    public SeatVO getSeatMap(Long scheduleId) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException("排片不存在");
        }

        Hall hall = hallMapper.selectById(schedule.getHallId());
        if (hall == null) {
            throw new BusinessException("影厅不存在");
        }

        List<Seat> seats = seatMapper.selectList(
                new LambdaQueryWrapper<Seat>().eq(Seat::getHallId, hall.getId()));

        List<Long> soldSeatIds = orderSeatMapper.selectList(
                new LambdaQueryWrapper<OrderSeat>().eq(OrderSeat::getScheduleId, scheduleId)
        ).stream().map(OrderSeat::getSeatId).collect(Collectors.toList());

        SeatVO vo = new SeatVO();
        vo.setScheduleId(scheduleId);
        vo.setHallId(hall.getId());
        vo.setHallName(hall.getName());
        vo.setRowCount(hall.getRowCount());
        vo.setColCount(hall.getColCount());

        List<SeatVO.SeatInfo> seatInfos = new ArrayList<>();
        for (Seat seat : seats) {
            SeatVO.SeatInfo info = new SeatVO.SeatInfo();
            info.setId(seat.getId());
            info.setRowNum(seat.getRowNum());
            info.setColNum(seat.getColNum());
            info.setSeatType(seat.getSeatType());

            String key = "seat:lock:" + scheduleId + ":" + seat.getId();
            boolean isLocked = Boolean.TRUE.equals(redisTemplate.hasKey(key));
            boolean isSold = soldSeatIds.contains(seat.getId());

            if (isSold) {
                info.setStatus(2);
            } else if (isLocked) {
                info.setStatus(1);
            } else {
                info.setStatus(0);
            }

            seatInfos.add(info);
        }

        vo.setSeats(seatInfos);
        return vo;
    }

    @Override
    public boolean lockSeats(Long scheduleId, List<Long> seatIds, String userId) {
        List<Long> lockedIds = new ArrayList<>();
        try {
            for (Long seatId : seatIds) {
                String key = "seat:lock:" + scheduleId + ":" + seatId;
                Boolean success = redisTemplate.opsForValue().setIfAbsent(key, userId, lockTimeout, TimeUnit.SECONDS);
                if (Boolean.FALSE.equals(success)) {
                    return false;
                }
                lockedIds.add(seatId);
            }
            return true;
        } catch (Exception e) {
            for (Long seatId : lockedIds) {
                redisTemplate.delete("seat:lock:" + scheduleId + ":" + seatId);
            }
            throw e;
        }
    }

    @Override
    public void unlockSeats(Long scheduleId, List<Long> seatIds, String userId) {
        for (Long seatId : seatIds) {
            String key = "seat:lock:" + scheduleId + ":" + seatId;
            String owner = redisTemplate.opsForValue().get(key);
            if (userId.equals(owner)) {
                redisTemplate.delete(key);
            }
        }
    }

    @Override
    public boolean areSeatsAvailable(Long scheduleId, List<Long> seatIds) {
        List<Long> soldSeatIds = orderSeatMapper.selectList(
                new LambdaQueryWrapper<OrderSeat>()
                        .eq(OrderSeat::getScheduleId, scheduleId)
                        .in(OrderSeat::getSeatId, seatIds)
        ).stream().map(OrderSeat::getSeatId).collect(Collectors.toList());

        if (!soldSeatIds.isEmpty()) {
            return false;
        }

        for (Long seatId : seatIds) {
            String key = "seat:lock:" + scheduleId + ":" + seatId;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                return false;
            }
        }

        return true;
    }
}
