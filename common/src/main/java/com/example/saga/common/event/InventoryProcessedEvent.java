package com.example.saga.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InventoryProcessedEvent(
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
        RESERVED,
        FAILED
    }

    public static InventoryProcessedEvent reserved(
            UUID orderId,
            Long userId,
            String productCode,
            int quantity,
            BigDecimal amount
    ) {
        return new InventoryProcessedEvent(
                UUID.randomUUID(),
                orderId,
                userId,
                productCode,
                quantity,
                amount,
                Status.RESERVED,
                "Inventory reserved successfully",
                Instant.now()
        );
    }

    public static InventoryProcessedEvent failed(
            UUID orderId,
            Long userId,
            String productCode,
            int quantity,
            BigDecimal amount,
            String reason
    ) {
        return new InventoryProcessedEvent(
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
