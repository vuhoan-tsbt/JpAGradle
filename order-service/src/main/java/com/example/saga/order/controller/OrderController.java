package com.example.saga.order.controller;

import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.order.dto.OrderDtos.CreateOrderRequest;
import com.example.saga.order.dto.OrderDtos.OrderResponse;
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
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return orderService.getMyOrders(principal);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        return orderService.getOrder(principal, orderId);
    }
}
