package com.example.saga.inventory.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invoices")
public class Invoice {

    public enum Status {
        ISSUED,
        VOIDED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    @Column(nullable = false, unique = true)
    private UUID orderId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 50)
    private String productCode;

    @Column(nullable = false, length = 120)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(length = 30)
    private String bankCode;

    @Column(length = 30)
    private String bankAccountNumber;

    @Column(length = 64)
    private String paymentTransactionRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(length = 255)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant issuedAt;

    protected Invoice() {
    }

    public Invoice(
            String invoiceNumber,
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
            String paymentTransactionRef,
            Status status,
            String note
    ) {
        this.invoiceNumber = invoiceNumber;
        this.orderId = orderId;
        this.userId = userId;
        this.username = username;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.bankCode = bankCode;
        this.bankAccountNumber = bankAccountNumber;
        this.paymentTransactionRef = paymentTransactionRef;
        this.status = status;
        this.note = note;
        this.issuedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public UUID getOrderId() {
        return orderId;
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

    public String getPaymentTransactionRef() {
        return paymentTransactionRef;
    }

    public Status getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }
}
