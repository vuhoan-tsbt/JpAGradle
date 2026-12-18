package com.example.saga.payment.repository;

import com.example.saga.payment.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    boolean existsByOrderId(UUID orderId);
    Optional<Payment> findByOrderId(UUID orderId);
    Page<Payment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
