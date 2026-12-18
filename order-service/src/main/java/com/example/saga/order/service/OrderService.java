package com.example.saga.order.service;

import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.common.web.PageResponse;
import com.example.saga.order.dto.OrderDtos.CreateOrderRequest;
import com.example.saga.order.dto.OrderDtos.OrderResponse;
import com.example.saga.order.dto.OrderDtos.PaymentCallbackRequest;
import com.example.saga.order.entity.Order;
import com.example.saga.order.entity.OutboxEvent;
import com.example.saga.order.entity.Product;
import com.example.saga.order.repository.OrderRepository;
import com.example.saga.order.repository.OutboxEventRepository;
import com.example.saga.order.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderResponse createOrder(JwtUserPrincipal principal, CreateOrderRequest request) {
        Product product = productRepository.findById(request.productCode().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sản phẩm không tồn tại: " + request.productCode()));

        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(request.quantity()));

        Order order = new Order(
                principal.userId(),
                principal.username(),
                product.getProductCode(),
                product.getName(),
                request.quantity(),
                unitPrice,
                totalAmount,
                request.bankCode().trim().toUpperCase(),
                request.bankAccountNumber().trim(),
                request.accountHolderName().trim()
        );
        orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.create(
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
                order.getAccountHolderName()
        );

        try {
            String payloadJson = objectMapper.writeValueAsString(event);
            OutboxEvent outbox = new OutboxEvent(
                    order.getId().toString(),
                    KafkaTopics.ORDER_EVENTS,
                    OrderCreatedEvent.class.getSimpleName(),
                    payloadJson
            );
            outboxEventRepository.save(outbox);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize OrderCreatedEvent for outbox", ex);
        }

        log.info("[SAGA-START] Order {} ({} x {}) saved with STK {} ({}). Outbox queued for {}",
                order.getId(), order.getQuantity(), order.getProductCode(),
                order.getBankAccountNumber(), order.getBankCode(), KafkaTopics.ORDER_EVENTS);

        return OrderResponse.from(order);
    }

    /**
     * Receives callback from payment-service after bank/wallet payment transfer or refund.
     */
    @Transactional
    public void handlePaymentCallback(PaymentCallbackRequest callback) {
        orderRepository.findById(callback.orderId()).ifPresent(order -> {
            switch (callback.status()) {
                case "COMPLETED" -> {
                    order.markPaymentCallbackPaid(callback.transactionRef());
                    log.info("[PAYMENT-CALLBACK] Order {} updated to PAID (txRef={})",
                            order.getId(), callback.transactionRef());
                }
                case "FAILED" -> {
                    if (order.getStatus() == Order.Status.PENDING) {
                        order.markPaymentCallbackFailed(callback.reason());
                        log.info("[PAYMENT-CALLBACK] Order {} CANCELLED due to payment failure: {}",
                                order.getId(), callback.reason());
                    }
                }
                case "REFUNDED" -> {
                    order.markPaymentCallbackRefunded(callback.reason());
                    log.info("[PAYMENT-CALLBACK] Order {} updated to REFUNDED/CANCELLED: {}",
                            order.getId(), callback.reason());
                }
                default -> log.warn("[PAYMENT-CALLBACK] Unknown status {} for order {}", callback.status(), order.getId());
            }
            orderRepository.save(order);
        });
    }

    public PageResponse<OrderResponse> getMyOrders(JwtUserPrincipal principal, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        return PageResponse.from(
                orderRepository.findByUserIdOrderByCreatedAtDesc(principal.userId(), PageRequest.of(safePage, safeSize)),
                OrderResponse::from
        );
    }

    public OrderResponse getOrder(JwtUserPrincipal principal, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getUserId().equals(principal.userId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this order");
        }
        return OrderResponse.from(order);
    }
}
