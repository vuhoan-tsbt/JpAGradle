package com.example.saga.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentProcessedEvent(
        UUID eventId,
        UUID orderId,
        Long userId,
        String username,
        String productCode,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal amount,
        String bankCode,
        String bankAccountNumber,
        String transactionRef,
        Status status,
        String reason,
        Instant processedAt
) {
    public enum Status {
        COMPLETED,
        FAILED
    }

    public static PaymentProcessedEvent completed(
            OrderCreatedEvent order,
            String transactionRef
    ) {
        return new PaymentProcessedEvent(
                UUID.randomUUID(),
                order.orderId(),
                order.userId(),
                order.username(),
                order.productCode(),
                order.productName(),
                order.quantity(),
                order.unitPrice(),
                order.totalAmount(),
                order.bankCode(),
                order.bankAccountNumber(),
                transactionRef,
                Status.COMPLETED,
                "Payment transferred via " + order.bankCode() + " (" + order.bankAccountNumber() + ")",
                Instant.now()
        );
    }

    public static PaymentProcessedEvent failed(
            OrderCreatedEvent order,
            String reason
    ) {
        return new PaymentProcessedEvent(
                UUID.randomUUID(),
                order.orderId(),
                order.userId(),
                order.username(),
                order.productCode(),
                order.productName(),
                order.quantity(),
                order.unitPrice(),
                order.totalAmount(),
                order.bankCode(),
                order.bankAccountNumber(),
                null,
                Status.FAILED,
                reason,
                Instant.now()
        );
    }
}
