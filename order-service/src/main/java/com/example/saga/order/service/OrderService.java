package com.example.saga.order.service;

import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.order.dto.OrderDtos.CreateOrderRequest;
import com.example.saga.order.dto.OrderDtos.OrderResponse;
import com.example.saga.order.entity.Order;
import com.example.saga.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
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
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public OrderResponse createOrder(JwtUserPrincipal principal, CreateOrderRequest request) {
        BigDecimal totalAmount = request.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));

        Order order = new Order(
                principal.userId(),
                principal.username(),
                request.productCode().toUpperCase(),
                request.quantity(),
                totalAmount
        );
        orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.create(
                order.getId(),
                order.getUserId(),
                order.getUsername(),
                order.getProductCode(),
                order.getQuantity(),
                order.getTotalAmount()
        );

        // Use orderId as Kafka message key to keep all events for the same order in order (same partition).
        kafkaTemplate.send(KafkaTopics.ORDER_EVENTS, order.getId().toString(), event);
        log.info("[SAGA-START] Order {} created (PENDING). Published OrderCreatedEvent to {}",
                order.getId(), KafkaTopics.ORDER_EVENTS);

        return OrderResponse.from(order);
    }

    public List<OrderResponse> getMyOrders(JwtUserPrincipal principal) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(principal.userId())
                .stream()
                .map(OrderResponse::from)
                .toList();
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
