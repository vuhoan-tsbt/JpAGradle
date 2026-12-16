package com.example.saga.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        Long userId,
        String username,
        String productCode,
        int quantity,
        BigDecimal totalAmount,
        Instant createdAt
) {
    public static OrderCreatedEvent create(
            UUID orderId,
            Long userId,
            String username,
            String productCode,
            int quantity,
            BigDecimal totalAmount
    ) {
        return new OrderCreatedEvent(
                UUID.randomUUID(),
                orderId,
                userId,
                username,
                productCode,
                quantity,
                totalAmount,
                Instant.now()
        );
    }
}
