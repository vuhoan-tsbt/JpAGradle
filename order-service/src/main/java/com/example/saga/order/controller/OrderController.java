package com.example.saga.order.controller;

import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.common.web.PageResponse;
import com.example.saga.order.dto.OrderDtos.CreateOrderRequest;
import com.example.saga.order.dto.OrderDtos.OrderResponse;
import com.example.saga.order.dto.OrderDtos.PaymentCallbackRequest;
import com.example.saga.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OrderResponse createOrder(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return orderService.createOrder(principal, request);
    }

    @GetMapping
    public PageResponse<OrderResponse> getMyOrders(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return orderService.getMyOrders(principal, page, size);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        return orderService.getOrder(principal, orderId);
    }

    /**
     * Internal callback invoked by payment-service after processing payment transfer or refund.
     */
    @PostMapping("/internal/payment-callback")
    @ResponseStatus(HttpStatus.OK)
    public void paymentCallback(@RequestBody PaymentCallbackRequest callback) {
        orderService.handlePaymentCallback(callback);
    }
}
