package com.example.saga.payment.kafka;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
public class PaymentSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentSagaConsumer.class);

    private final PaymentService paymentService;

    public PaymentSagaConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), autoCreateTopics = "true")
    @KafkaListener(topics = KafkaTopics.ORDER_EVENTS, groupId = "payment-service-group")
    public void onOrderCreated(OrderCreatedEvent event) {
        paymentService.processOrderPayment(event);
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), autoCreateTopics = "true")
    @KafkaListener(topics = KafkaTopics.INVENTORY_EVENTS, groupId = "payment-service-group")
    public void onInventoryProcessed(InventoryProcessedEvent event) {
        paymentService.compensatePayment(event);
    }

    @DltHandler
    public void handleDlt(Object payload, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("[PAYMENT-DLT] Message moved to Dead Letter Topic {}: {}", topic, payload);
    }
}
