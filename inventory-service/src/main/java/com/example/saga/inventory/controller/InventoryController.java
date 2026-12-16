package com.example.saga.inventory.controller;

import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public record RestockRequest(@NotBlank String productCode, @Min(1) int quantity) {
    }

    @GetMapping
    public List<ProductInventory> listInventory() {
        return inventoryService.listAll();
    }

    @PostMapping("/restock")
    public ProductInventory restock(@Valid @RequestBody RestockRequest request) {
        return inventoryService.restock(request.productCode(), request.quantity());
    }
}
