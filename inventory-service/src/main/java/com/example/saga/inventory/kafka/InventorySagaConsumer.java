package com.example.saga.inventory.kafka;

import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.inventory.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventorySagaConsumer {

    private final InventoryService inventoryService;

    public InventorySagaConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_EVENTS, groupId = "inventory-service-group")
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        inventoryService.reserveInventory(event);
    }
}
