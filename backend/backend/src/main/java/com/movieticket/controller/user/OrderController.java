package com.movieticket.controller.user;

import com.movieticket.common.PageResult;
import com.movieticket.common.Result;
import com.movieticket.dto.CreateOrderDTO;
import com.movieticket.dto.PayOrderDTO;
import com.movieticket.service.OrderService;
import com.movieticket.vo.OrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<OrderVO> createOrder(
            @Valid @RequestBody CreateOrderDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.valueOf(userDetails.getUsername());
        return Result.success(orderService.createOrder(userId, dto));
    }

    @PostMapping("/pay")
    public Result<?> payOrder(
            @Valid @RequestBody PayOrderDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.valueOf(userDetails.getUsername());
        boolean success = orderService.payOrder(userId, dto.getOrderId(), dto.getPayType());
        return success ? Result.success() : Result.error("支付失败");
    }

    @PutMapping("/cancel/{id}")
    public Result<?> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.valueOf(userDetails.getUsername());
        boolean success = orderService.cancelOrder(userId, id);
        return success ? Result.success() : Result.error("取消失败");
    }

    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.valueOf(userDetails.getUsername());
        return Result.success(orderService.getUserOrders(userId, page, size, status));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.valueOf(userDetails.getUsername());
        return Result.success(orderService.getOrderDetail(userId, id));
    }
}
