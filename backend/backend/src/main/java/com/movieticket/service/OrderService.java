package com.movieticket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movieticket.common.PageResult;
import com.movieticket.dto.CreateOrderDTO;
import com.movieticket.entity.Order;
import com.movieticket.vo.OrderVO;

public interface OrderService extends IService<Order> {
    OrderVO createOrder(Long userId, CreateOrderDTO dto);
    boolean payOrder(Long userId, Long orderId, Integer payType);
    boolean cancelOrder(Long userId, Long orderId);
    PageResult<OrderVO> getUserOrders(Long userId, int page, int size, Integer status);
    OrderVO getOrderDetail(Long userId, Long orderId);
    void cancelExpiredOrders();
}
