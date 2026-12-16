package com.example.saga.payment.repository;

import com.example.saga.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    boolean existsByOrderId(UUID orderId);
    Optional<Payment> findByOrderId(UUID orderId);
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
}
