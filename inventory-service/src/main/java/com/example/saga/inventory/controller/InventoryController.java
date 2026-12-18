package com.example.saga.inventory.controller;

import com.example.saga.common.web.PageResponse;
import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
    public PageResponse<ProductInventory> listInventory(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return inventoryService.listInventory(keyword, page, size);
    }

    @GetMapping("/stocks")
    public Map<String, Integer> getStocksByCodes(@RequestParam List<String> codes) {
        return inventoryService.getStocksByCodes(codes);
    }

    @PostMapping("/restock")
    public ProductInventory restock(@Valid @RequestBody RestockRequest request) {
        return inventoryService.restock(request.productCode(), request.quantity());
    }
}
