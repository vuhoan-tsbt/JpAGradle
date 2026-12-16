package com.example.saga.inventory.repository;

import com.example.saga.inventory.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {
    boolean existsByOrderId(UUID orderId);
}
