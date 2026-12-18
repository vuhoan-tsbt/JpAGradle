package com.example.saga.order.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    public enum Status {
        PENDING,
        PAID,
        COMPLETED,
        CANCELLED
    }

    @Id
    private UUID id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 50)
    private String productCode;

    @Column(length = 120)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(length = 30)
    private String bankCode;

    @Column(length = 30)
    private String bankAccountNumber;

    @Column(length = 80)
    private String accountHolderName;

    @Column(length = 20)
    private String paymentStatus;

    @Column(length = 64)
    private String paymentTransactionRef;

    @Column(length = 64)
    private String invoiceNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(length = 255)
    private String failureReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Order() {
    }

    public Order(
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
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.username = username;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.bankCode = bankCode;
        this.bankAccountNumber = bankAccountNumber;
        this.accountHolderName = accountHolderName;
        this.paymentStatus = "PENDING";
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void markPaymentCallbackPaid(String transactionRef) {
        this.paymentStatus = "COMPLETED";
        this.paymentTransactionRef = transactionRef;
        if (this.status == Status.PENDING) {
            this.status = Status.PAID;
        }
        this.updatedAt = Instant.now();
    }

    public void markPaymentCallbackFailed(String reason) {
        this.paymentStatus = "FAILED";
        this.status = Status.CANCELLED;
        this.failureReason = "Payment failed: " + reason;
        this.updatedAt = Instant.now();
    }

    public void markPaymentCallbackRefunded(String reason) {
        this.paymentStatus = "REFUNDED";
        this.status = Status.CANCELLED;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    public void markCompleted(String invoiceNumber) {
        this.status = Status.COMPLETED;
        this.paymentStatus = "COMPLETED";
        this.invoiceNumber = invoiceNumber;
        this.failureReason = null;
        this.updatedAt = Instant.now();
    }

    public void markCancelled(String reason) {
        this.status = Status.CANCELLED;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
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

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getPaymentTransactionRef() {
        return paymentTransactionRef;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public Status getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
