package com.example.saga.payment.controller;

import com.example.saga.common.security.JwtUserPrincipal;
import com.example.saga.common.web.PageResponse;
import com.example.saga.payment.entity.Payment;
import com.example.saga.payment.entity.Wallet;
import com.example.saga.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public record TopUpRequest(@NotNull @DecimalMin("1.00") BigDecimal amount) {
    }

    @GetMapping("/wallet")
    public Wallet getMyWallet(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return paymentService.getOrCreateWallet(principal.userId());
    }

    @PostMapping("/wallet/topup")
    public Wallet topUp(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody TopUpRequest request
    ) {
        return paymentService.topUp(principal.userId(), request.amount());
    }

    @GetMapping("/history")
    public PageResponse<Payment> getMyPayments(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return paymentService.getUserPayments(principal.userId(), page, size);
    }
}
