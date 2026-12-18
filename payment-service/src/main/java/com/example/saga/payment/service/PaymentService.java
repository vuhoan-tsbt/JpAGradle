package com.example.saga.payment.service;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.common.web.PageResponse;
import com.example.saga.payment.client.OrderCallbackClient;
import com.example.saga.payment.entity.Payment;
import com.example.saga.payment.entity.Wallet;
import com.example.saga.payment.repository.PaymentRepository;
import com.example.saga.payment.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OrderCallbackClient orderCallbackClient;
    private final BigDecimal defaultInitialBalance;

    public PaymentService(
            WalletRepository walletRepository,
            PaymentRepository paymentRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            OrderCallbackClient orderCallbackClient,
            @Value("${app.payment.default-initial-balance:5000.00}") BigDecimal defaultInitialBalance
    ) {
        this.walletRepository = walletRepository;
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.orderCallbackClient = orderCallbackClient;
        this.defaultInitialBalance = defaultInitialBalance;
    }

    @Transactional
    public Wallet getOrCreateWallet(Long userId) {
        return walletRepository.findById(userId)
                .orElseGet(() -> walletRepository.save(new Wallet(userId, defaultInitialBalance)));
    }

    @Transactional
    public Wallet topUp(Long userId, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId);
        wallet.credit(amount);
        return walletRepository.save(wallet);
    }

    public PageResponse<Payment> getUserPayments(Long userId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        return PageResponse.from(
                paymentRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(safePage, safeSize))
        );
    }

    @Transactional
    public void processOrderPayment(OrderCreatedEvent event) {
        if (paymentRepository.existsByOrderId(event.orderId())) {
            log.warn("Payment for order {} already processed. Skipping duplicate event.", event.orderId());
            return;
        }

        Wallet wallet = getOrCreateWallet(event.userId());
        String stk = event.bankAccountNumber() != null ? event.bankAccountNumber() : "";
        String bank = event.bankCode() != null ? event.bankCode() : "WALLET";
        PaymentProcessedEvent resultEvent;

        // Demo bank account validation: accounts starting with "0000" simulate rejected bank transfer
        if (stk.startsWith("0000")) {
            String reason = "Tài khoản ngân hàng " + bank + " (" + stk + ") bị từ chối hoặc tạm khóa";
            paymentRepository.save(new Payment(
                    event.orderId(), event.userId(), event.totalAmount(),
                    bank, stk, event.accountHolderName(), null,
                    Payment.Status.FAILED, reason
            ));
            resultEvent = PaymentProcessedEvent.failed(event, reason);
            orderCallbackClient.notifyOrderService(event.orderId(), "FAILED", null, reason);
            log.info("[SAGA-PAYMENT-FAIL] Order {} bank account rejected: {}", event.orderId(), reason);
        } else if (wallet.hasEnoughBalance(event.totalAmount())) {
            wallet.debit(event.totalAmount());
            walletRepository.save(wallet);

            String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String note = "Chuyển khoản qua " + bank + " - STK " + stk;
            paymentRepository.save(new Payment(
                    event.orderId(), event.userId(), event.totalAmount(),
                    bank, stk, event.accountHolderName(), txRef,
                    Payment.Status.COMPLETED, note
            ));

            resultEvent = PaymentProcessedEvent.completed(event, txRef);
            // Send callback to order-service immediately after payment transfer
            orderCallbackClient.notifyOrderService(event.orderId(), "COMPLETED", txRef, note);
            log.info("[SAGA-PAYMENT-OK] Transferred {} via {} ({}) for order {} (txRef={}). Remaining: {}",
                    event.totalAmount(), bank, stk, event.orderId(), txRef, wallet.getBalance());
        } else {
            String reason = String.format("Số dư không đủ (cần=%s, hiện có=%s)",
                    event.totalAmount(), wallet.getBalance());
            paymentRepository.save(new Payment(
                    event.orderId(), event.userId(), event.totalAmount(),
                    bank, stk, event.accountHolderName(), null,
                    Payment.Status.FAILED, reason
            ));

            resultEvent = PaymentProcessedEvent.failed(event, reason);
            orderCallbackClient.notifyOrderService(event.orderId(), "FAILED", null, reason);
            log.info("[SAGA-PAYMENT-FAIL] Order {} failed: {}", event.orderId(), reason);
        }

        kafkaTemplate.send(KafkaTopics.PAYMENT_EVENTS, event.orderId().toString(), resultEvent);
    }

    /**
     * Compensating transaction: refund user's wallet/bank when Inventory step fails & send callback to order-service.
     */
    @Transactional
    public void compensatePayment(InventoryProcessedEvent event) {
        if (event.status() != InventoryProcessedEvent.Status.FAILED) {
            return;
        }

        paymentRepository.findByOrderId(event.orderId()).ifPresent(payment -> {
            if (payment.getStatus() != Payment.Status.COMPLETED) {
                log.debug("Payment for order {} is in status {}. No refund needed.",
                        event.orderId(), payment.getStatus());
                return;
            }

            Wallet wallet = getOrCreateWallet(payment.getUserId());
            wallet.credit(payment.getAmount());
            walletRepository.save(wallet);

            String refundReason = "Hoàn tiền về " + payment.getBankCode() + " (" + payment.getBankAccountNumber()
                    + ") do kho hết hàng: " + event.reason();
            payment.markRefunded(refundReason);
            paymentRepository.save(payment);

            orderCallbackClient.notifyOrderService(event.orderId(), "REFUNDED", payment.getTransactionRef(), refundReason);
            log.info("[SAGA-COMPENSATE-REFUND] Refunded {} to user {} for order {}. New balance: {}",
                    payment.getAmount(), payment.getUserId(), event.orderId(), wallet.getBalance());
        });
    }
}
