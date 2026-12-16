package com.example.saga.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentProcessedEvent(
        UUID eventId,
        UUID orderId,
        Long userId,
        String productCode,
        int quantity,
        BigDecimal amount,
        Status status,
        String reason,
        Instant processedAt
) {
    public enum Status {
        COMPLETED,
        FAILED
    }

    public static PaymentProcessedEvent completed(
            UUID orderId,
            Long userId,
            String productCode,
            int quantity,
            BigDecimal amount
    ) {
        return new PaymentProcessedEvent(
                UUID.randomUUID(),
                orderId,
                userId,
                productCode,
                quantity,
                amount,
                Status.COMPLETED,
                "Payment deducted successfully",
                Instant.now()
        );
    }

    public static PaymentProcessedEvent failed(
            UUID orderId,
            Long userId,
            String productCode,
            int quantity,
            BigDecimal amount,
            String reason
    ) {
        return new PaymentProcessedEvent(
                UUID.randomUUID(),
                orderId,
                userId,
                productCode,
                quantity,
                amount,
                Status.FAILED,
                reason,
                Instant.now()
        );
    }
}
