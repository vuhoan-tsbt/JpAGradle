package com.example.saga.inventory.repository;

import com.example.saga.inventory.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Page<Invoice> findByUserIdOrderByIssuedAtDesc(Long userId, Pageable pageable);
    Optional<Invoice> findByOrderId(UUID orderId);
}
