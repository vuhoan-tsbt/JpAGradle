package com.example.saga.payment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class Payment {

    public enum Status {
        COMPLETED,
        FAILED,
        REFUNDED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID orderId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 30)
    private String bankCode;

    @Column(length = 30)
    private String bankAccountNumber;

    @Column(length = 80)
    private String accountHolderName;

    @Column(length = 64)
    private String transactionRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(length = 255)
    private String reason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Payment() {
    }

    public Payment(
            UUID orderId,
            Long userId,
            BigDecimal amount,
            String bankCode,
            String bankAccountNumber,
            String accountHolderName,
            String transactionRef,
            Status status,
            String reason
    ) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.bankCode = bankCode;
        this.bankAccountNumber = bankAccountNumber;
        this.accountHolderName = accountHolderName;
        this.transactionRef = transactionRef;
        this.status = status;
        this.reason = reason;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void markRefunded(String refundReason) {
        this.status = Status.REFUNDED;
        this.reason = refundReason;
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBankCode() {
        return bankCode;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public Status getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
