package com.example.saga.payment.service;

import com.example.saga.common.event.InventoryProcessedEvent;
import com.example.saga.common.event.OrderCreatedEvent;
import com.example.saga.common.event.PaymentProcessedEvent;
import com.example.saga.common.kafka.KafkaTopics;
import com.example.saga.payment.entity.Payment;
import com.example.saga.payment.entity.Wallet;
import com.example.saga.payment.repository.PaymentRepository;
import com.example.saga.payment.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final BigDecimal defaultInitialBalance;

    public PaymentService(
            WalletRepository walletRepository,
            PaymentRepository paymentRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.payment.default-initial-balance:5000.00}") BigDecimal defaultInitialBalance
    ) {
        this.walletRepository = walletRepository;
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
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

    public List<Payment> getUserPayments(Long userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void processOrderPayment(OrderCreatedEvent event) {
        // Idempotency guard for Kafka at-least-once delivery
        if (paymentRepository.existsByOrderId(event.orderId())) {
            log.warn("Payment for order {} already processed. Skipping duplicate event.", event.orderId());
            return;
        }

        Wallet wallet = getOrCreateWallet(event.userId());
        PaymentProcessedEvent resultEvent;

        if (wallet.hasEnoughBalance(event.totalAmount())) {
            wallet.debit(event.totalAmount());
            walletRepository.save(wallet);

            paymentRepository.save(new Payment(
                    event.orderId(),
                    event.userId(),
                    event.totalAmount(),
                    Payment.Status.COMPLETED,
                    "Deducted from wallet"
            ));

            resultEvent = PaymentProcessedEvent.completed(
                    event.orderId(),
                    event.userId(),
                    event.productCode(),
                    event.quantity(),
                    event.totalAmount()
            );
            log.info("[SAGA-PAYMENT-OK] Deducted {} from user {} for order {}. Remaining balance: {}",
                    event.totalAmount(), event.userId(), event.orderId(), wallet.getBalance());
        } else {
            String reason = String.format("Insufficient balance (required=%s, available=%s)",
                    event.totalAmount(), wallet.getBalance());
            paymentRepository.save(new Payment(
                    event.orderId(),
                    event.userId(),
                    event.totalAmount(),
                    Payment.Status.FAILED,
                    reason
            ));

            resultEvent = PaymentProcessedEvent.failed(
                    event.orderId(),
                    event.userId(),
                    event.productCode(),
                    event.quantity(),
                    event.totalAmount(),
                    reason
            );
            log.info("[SAGA-PAYMENT-FAIL] Order {} failed: {}", event.orderId(), reason);
        }

        kafkaTemplate.send(KafkaTopics.PAYMENT_EVENTS, event.orderId().toString(), resultEvent);
    }

    /**
     * Compensating transaction: refund user's wallet when Inventory step fails.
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

            payment.markRefunded("Refunded due to inventory failure: " + event.reason());
            paymentRepository.save(payment);

            log.info("[SAGA-COMPENSATE-REFUND] Refunded {} to user {} for order {}. New balance: {}",
                    payment.getAmount(), payment.getUserId(), event.orderId(), wallet.getBalance());
        });
    }
}
