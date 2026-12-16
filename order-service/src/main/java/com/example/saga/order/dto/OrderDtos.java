package com.example.saga.order.dto;

import com.example.saga.order.entity.Order;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotBlank String productCode,
            @Min(1) int quantity,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice
    ) {
    }

    public record OrderResponse(
            UUID orderId,
            Long userId,
            String username,
            String productCode,
            int quantity,
            BigDecimal totalAmount,
            Order.Status status,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getUserId(),
                    order.getUsername(),
                    order.getProductCode(),
                    order.getQuantity(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getFailureReason(),
                    order.getCreatedAt(),
                    order.getUpdatedAt()
            );
        }
    }
}
