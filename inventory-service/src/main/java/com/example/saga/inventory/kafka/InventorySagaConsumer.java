package com.example.saga.inventory.kafka;

import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.inventory.service.InventoryService;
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
public class InventorySagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventorySagaConsumer.class);

    private final InventoryService inventoryService;

    public InventorySagaConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), autoCreateTopics = "true")
    @KafkaListener(topics = KafkaTopics.PAYMENT_EVENTS, groupId = "inventory-service-group")
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        inventoryService.reserveInventory(event);
    }

    @DltHandler
    public void handleDlt(Object payload, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("[INVENTORY-DLT] Message moved to Dead Letter Topic {}: {}", topic, payload);
    }
}
