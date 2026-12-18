package com.example.saga.payment.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

/**
 * Sends synchronous HTTP callback back to order-service after payment transfer or refund.
 */
@Component
public class OrderCallbackClient {

    private static final Logger log = LoggerFactory.getLogger(OrderCallbackClient.class);

    private final RestClient restClient;
    private final String callbackUrl;

    public OrderCallbackClient(
            @Value("${app.order-service.callback-url:http://localhost:8082/api/orders/internal/payment-callback}") String callbackUrl
    ) {
        this.restClient = RestClient.create();
        this.callbackUrl = callbackUrl;
    }

    public record CallbackPayload(UUID orderId, String status, String transactionRef, String reason) {
    }

    public void notifyOrderService(UUID orderId, String status, String transactionRef, String reason) {
        try {
            restClient.post()
                    .uri(callbackUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CallbackPayload(orderId, status, transactionRef, reason))
                    .retrieve()
                    .toBodilessEntity();
            log.info("[CALLBACK-SENT] Notified order-service: orderId={}, status={}, txRef={}",
                    orderId, status, transactionRef);
        } catch (Exception ex) {
            log.warn("[CALLBACK-WARN] Failed to send HTTP callback to order-service for order {}: {}",
                    orderId, ex.getMessage());
        }
    }
}
