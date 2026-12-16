package com.example.saga.inventory.service;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.inventory.entity.InventoryReservation;
import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.repository.InventoryReservationRepository;
import com.example.saga.inventory.repository.ProductInventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ProductInventoryRepository productRepository;
    private final InventoryReservationRepository reservationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public InventoryService(
            ProductInventoryRepository productRepository,
            InventoryReservationRepository reservationRepository,
            KafkaTemplate<String, Object> kafkaTemplate
    ) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public List<ProductInventory> listAll() {
        return productRepository.findAll();
    }

    @Transactional
    public ProductInventory restock(String productCode, int quantity) {
        ProductInventory product = productRepository.findById(productCode.toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.restock(quantity);
        return productRepository.save(product);
    }

    @Transactional
    public void reserveInventory(PaymentProcessedEvent event) {
        if (event.status() != PaymentProcessedEvent.Status.COMPLETED) {
            return;
        }

        // Idempotency guard
        if (reservationRepository.existsByOrderId(event.orderId())) {
            log.warn("Inventory for order {} already processed. Skipping duplicate event.", event.orderId());
            return;
        }

        ProductInventory product = productRepository.findById(event.productCode()).orElse(null);
        InventoryProcessedEvent resultEvent;

        if (product == null) {
            String reason = "Product not found: " + event.productCode();
            reservationRepository.save(new InventoryReservation(
                    event.orderId(), event.productCode(), event.quantity(),
                    InventoryReservation.Status.FAILED, reason
            ));
            resultEvent = InventoryProcessedEvent.failed(
                    event.orderId(), event.userId(), event.productCode(),
                    event.quantity(), event.amount(), reason
            );
            log.info("[SAGA-INVENTORY-FAIL] Order {} failed: {}", event.orderId(), reason);
        } else if (!product.hasEnoughStock(event.quantity())) {
            String reason = String.format("Insufficient stock for %s (requested=%d, available=%d)",
                    event.productCode(), event.quantity(), product.getAvailableStock());
            reservationRepository.save(new InventoryReservation(
                    event.orderId(), event.productCode(), event.quantity(),
                    InventoryReservation.Status.FAILED, reason
            ));
            resultEvent = InventoryProcessedEvent.failed(
                    event.orderId(), event.userId(), event.productCode(),
                    event.quantity(), event.amount(), reason
            );
            log.info("[SAGA-INVENTORY-FAIL] Order {} failed: {} -> triggering payment refund & order cancel",
                    event.orderId(), reason);
        } else {
            product.deduct(event.quantity());
            productRepository.save(product);

            reservationRepository.save(new InventoryReservation(
                    event.orderId(), event.productCode(), event.quantity(),
                    InventoryReservation.Status.RESERVED, "Stock deducted"
            ));
            resultEvent = InventoryProcessedEvent.reserved(
                    event.orderId(), event.userId(), event.productCode(),
                    event.quantity(), event.amount()
            );
            log.info("[SAGA-INVENTORY-OK] Reserved {} x {} for order {}. Remaining stock: {}",
                    event.quantity(), event.productCode(), event.orderId(), product.getAvailableStock());
        }

        kafkaTemplate.send(KafkaTopics.INVENTORY_EVENTS, event.orderId().toString(), resultEvent);
    }
}
