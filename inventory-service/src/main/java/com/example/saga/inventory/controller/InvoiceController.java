package com.example.saga.inventory.controller;

import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.common.web.PageResponse;
import com.example.saga.inventory.entity.Invoice;
import com.example.saga.inventory.service.InventoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InventoryService inventoryService;

    public InvoiceController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public PageResponse<Invoice> getMyInvoices(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return inventoryService.getUserInvoices(principal.userId(), page, size);
    }

    @GetMapping("/{orderId}")
    public Invoice getInvoiceDetail(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable UUID orderId
    ) {
        return inventoryService.getInvoiceByOrderId(principal.userId(), orderId);
    }
}
