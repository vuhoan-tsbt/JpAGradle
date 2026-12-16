package com.example.saga.payment.kafka;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentSagaConsumer {

    private final PaymentService paymentService;

    public PaymentSagaConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(topics = KafkaTopics.ORDER_EVENTS, groupId = "payment-service-group")
    public void onOrderCreated(OrderCreatedEvent event) {
        paymentService.processOrderPayment(event);
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_EVENTS, groupId = "payment-service-group")
    public void onInventoryProcessed(InventoryProcessedEvent event) {
        paymentService.compensatePayment(event);
    }
}
