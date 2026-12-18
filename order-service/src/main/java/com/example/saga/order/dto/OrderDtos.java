package com.example.saga.order.dto;

import com.example.saga.order.entity.Order;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotBlank(message = "Mã sản phẩm không được để trống")
            String productCode,

            @Min(value = 1, message = "Số lượng tối thiểu là 1")
            int quantity,

            @NotBlank(message = "Vui lòng chọn ngân hàng thanh toán")
            String bankCode,

            @NotBlank(message = "Vui lòng nhập số tài khoản (STK)")
            @Pattern(regexp = "^[0-9]{6,20}$", message = "Số tài khoản phải gồm từ 6 đến 20 chữ số")
            String bankAccountNumber,

            @NotBlank(message = "Vui lòng nhập tên chủ tài khoản")
            String accountHolderName
    ) {
    }

    public record PaymentCallbackRequest(
            UUID orderId,
            String status,
            String transactionRef,
            String reason
    ) {
    }

    public record OrderResponse(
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
            String paymentStatus,
            String paymentTransactionRef,
            String invoiceNumber,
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
                    order.getProductName(),
                    order.getQuantity(),
                    order.getUnitPrice(),
                    order.getTotalAmount(),
                    order.getBankCode(),
                    order.getBankAccountNumber(),
                    order.getAccountHolderName(),
                    order.getPaymentStatus(),
                    order.getPaymentTransactionRef(),
                    order.getInvoiceNumber(),
                    order.getStatus(),
                    order.getFailureReason(),
                    order.getCreatedAt(),
                    order.getUpdatedAt()
            );
        }
    }
}
