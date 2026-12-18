package com.example.saga.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
@Table(name = "product_inventory")
public class ProductInventory {

    @Id
    @Column(length = 50)
    private String productCode;

    @Column(nullable = false, length = 100)
    private String productName;

    @Column(nullable = false)
    private int availableStock;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ProductInventory() {
    }

    public ProductInventory(String productCode, String productName, int availableStock) {
        this.productCode = productCode;
        this.productName = productName;
        this.availableStock = availableStock;
        this.updatedAt = Instant.now();
    }

    public boolean hasEnoughStock(int quantity) {
        return this.availableStock >= quantity;
    }

    public void deduct(int quantity) {
        this.availableStock -= quantity;
        this.updatedAt = Instant.now();
    }

    public void restock(int quantity) {
        this.availableStock += quantity;
        this.updatedAt = Instant.now();
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
