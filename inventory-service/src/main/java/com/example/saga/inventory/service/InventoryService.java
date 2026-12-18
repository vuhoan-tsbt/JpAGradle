package com.example.saga.inventory.service;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.common.web.PageResponse;
import com.example.saga.inventory.entity.InventoryReservation;
import com.example.saga.inventory.entity.Invoice;
import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.repository.InventoryReservationRepository;
import com.example.saga.inventory.repository.InvoiceRepository;
import com.example.saga.inventory.repository.ProductInventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ProductInventoryRepository productRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InvoiceRepository invoiceRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public InventoryService(
            ProductInventoryRepository productRepository,
            InventoryReservationRepository reservationRepository,
            InvoiceRepository invoiceRepository,
            KafkaTemplate<String, Object> kafkaTemplate
    ) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
        this.invoiceRepository = invoiceRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public PageResponse<ProductInventory> listInventory(String keyword, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 60);
        int safePage = Math.max(page, 0);
        return PageResponse.from(productRepository.search(keyword, PageRequest.of(safePage, safeSize)));
    }

    public Map<String, Integer> getStocksByCodes(List<String> codes) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (codes == null || codes.isEmpty()) {
            return result;
        }
        List<String> normalized = codes.stream().map(String::toUpperCase).toList();
        for (ProductInventory item : productRepository.findByProductCodeIn(normalized)) {
            result.put(item.getProductCode(), item.getAvailableStock());
        }
        return result;
    }

    public PageResponse<Invoice> getUserInvoices(Long userId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        return PageResponse.from(invoiceRepository.findByUserIdOrderByIssuedAtDesc(userId, PageRequest.of(safePage, safeSize)));
    }

    public Invoice getInvoiceByOrderId(Long userId, UUID orderId) {
        Invoice invoice = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn cho đơn hàng này"));
        if (!invoice.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem hóa đơn này");
        }
        return invoice;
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

        if (reservationRepository.existsByOrderId(event.orderId())) {
            log.warn("Inventory for order {} already processed. Skipping duplicate event.", event.orderId());
            return;
        }

        ProductInventory product = productRepository.findById(event.productCode()).orElse(null);
        String invoiceNumber = "INV-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String productName = event.productName() != null ? event.productName() : (product != null ? product.getProductName() : event.productCode());
        BigDecimal unitPrice = event.unitPrice() != null ? event.unitPrice() : event.amount();
        String username = event.username() != null ? event.username() : ("user#" + event.userId());

        InventoryProcessedEvent resultEvent;

        if (product == null) {
            String reason = "Product not found: " + event.productCode();
            reservationRepository.save(new InventoryReservation(
                    event.orderId(), event.productCode(), event.quantity(),
                    InventoryReservation.Status.FAILED, reason
            ));
            invoiceRepository.save(new Invoice(
                    invoiceNumber, event.orderId(), event.userId(), username,
                    event.productCode(), productName, event.quantity(), unitPrice, event.amount(),
                    event.bankCode(), event.bankAccountNumber(), event.transactionRef(),
                    Invoice.Status.VOIDED, "Hủy hóa đơn (hoàn tiền): " + reason
            ));
            resultEvent = InventoryProcessedEvent.failed(
                    event.orderId(), event.userId(), event.productCode(),
                    event.quantity(), event.amount(), reason
            );
            log.info("[SAGA-INVENTORY-FAIL] Order {} failed: {}", event.orderId(), reason);
        } else if (!product.hasEnoughStock(event.quantity())) {
            String reason = String.format("Không đủ tồn kho cho %s (yêu cầu=%d, còn=%d)",
                    event.productCode(), event.quantity(), product.getAvailableStock());
            reservationRepository.save(new InventoryReservation(
                    event.orderId(), event.productCode(), event.quantity(),
                    InventoryReservation.Status.FAILED, reason
            ));
            invoiceRepository.save(new Invoice(
                    invoiceNumber, event.orderId(), event.userId(), username,
                    event.productCode(), productName, event.quantity(), unitPrice, event.amount(),
                    event.bankCode(), event.bankAccountNumber(), event.transactionRef(),
                    Invoice.Status.VOIDED, "Hủy hóa đơn & hoàn tiền tự động: " + reason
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
            invoiceRepository.save(new Invoice(
                    invoiceNumber, event.orderId(), event.userId(), username,
                    event.productCode(), productName, event.quantity(), unitPrice, event.amount(),
                    event.bankCode(), event.bankAccountNumber(), event.transactionRef(),
                    Invoice.Status.ISSUED, "Đã xuất kho & phát hành hóa đơn điện tử"
            ));
            resultEvent = InventoryProcessedEvent.reserved(
                    event.orderId(), event.userId(), event.productCode(),
                    event.quantity(), event.amount(), invoiceNumber
            );
            log.info("[SAGA-INVENTORY-OK] Reserved {} x {} & issued invoice {} for order {}. Remaining stock: {}",
                    event.quantity(), event.productCode(), invoiceNumber, event.orderId(), product.getAvailableStock());
        }

        kafkaTemplate.send(KafkaTopics.INVENTORY_EVENTS, event.orderId().toString(), resultEvent);
    }
}
