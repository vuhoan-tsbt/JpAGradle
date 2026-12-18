package com.example.saga.order.kafka;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.order.entity.Order;
import com.example.saga.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaConsumer.class);

    private final OrderRepository orderRepository;

    public OrderSagaConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), autoCreateTopics = "true")
    @KafkaListener(topics = KafkaTopics.PAYMENT_EVENTS, groupId = "order-service-group")
    @Transactional
    public void handlePaymentEvent(PaymentProcessedEvent event) {
        if (event.status() != PaymentProcessedEvent.Status.FAILED) {
            return;
        }

        orderRepository.findById(event.orderId()).ifPresent(order -> {
            if (order.getStatus() == Order.Status.PENDING) {
                order.markCancelled("Payment failed: " + event.reason());
                orderRepository.save(order);
                log.info("[SAGA-CANCEL] Order {} cancelled due to payment failure: {}",
                        order.getId(), event.reason());
            }
        });
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), autoCreateTopics = "true")
    @KafkaListener(topics = KafkaTopics.INVENTORY_EVENTS, groupId = "order-service-group")
    @Transactional
    public void handleInventoryEvent(InventoryProcessedEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            if (order.getStatus() == Order.Status.COMPLETED || order.getStatus() == Order.Status.CANCELLED) {
                log.debug("Ignoring duplicate/late inventory event for order {} with status {}",
                        order.getId(), order.getStatus());
                return;
            }

            if (event.status() == InventoryProcessedEvent.Status.RESERVED) {
                order.markCompleted(event.invoiceNumber());
                orderRepository.save(order);
                log.info("[SAGA-COMPLETE] Order {} marked COMPLETED (invoice={})!",
                        order.getId(), event.invoiceNumber());
            } else {
                order.markCancelled("Inventory failed: " + event.reason() + " (Payment refunded)");
                orderRepository.save(order);
                log.info("[SAGA-CANCEL] Order {} cancelled due to inventory failure: {}",
                        order.getId(), event.reason());
            }
        });
    }

    @DltHandler
    public void handleDlt(Object payload, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("[ORDER-DLT] Message moved to Dead Letter Topic {}: {}", topic, payload);
    }
}
