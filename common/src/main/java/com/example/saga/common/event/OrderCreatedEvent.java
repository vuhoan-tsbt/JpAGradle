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
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        String bankCode,
        String bankAccountNumber,
        String accountHolderName,
        Instant createdAt
) {
    public static OrderCreatedEvent create(
            UUID orderId,
            Long userId,
            String username,
            String productCode,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            String bankCode,
            String bankAccountNumber,
            String accountHolderName
    ) {
        return new OrderCreatedEvent(
                UUID.randomUUID(),
                orderId,
                userId,
                username,
                productCode,
                productName,
                quantity,
                unitPrice,
                totalAmount,
                bankCode,
                bankAccountNumber,
                accountHolderName,
                Instant.now()
        );
    }
}
