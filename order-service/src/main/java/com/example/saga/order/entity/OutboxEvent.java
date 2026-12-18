package com.example.saga.order.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events", indexes = {
        @Index(name = "idx_outbox_status_created", columnList = "status, createdAt")
})
public class OutboxEvent {

    public enum Status {
        PENDING,
        SENT,
        FAILED
    }

    @Id
    private UUID id;

    @Column(nullable = false, length = 64)
    private String aggregateId;

    @Column(nullable = false, length = 100)
    private String topic;

    @Column(nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(nullable = false)
    private int retryCount;

    @Column(length = 500)
    private String lastError;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant sentAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(String aggregateId, String topic, String eventType, String payload) {
        this.id = UUID.randomUUID();
        this.aggregateId = aggregateId;
        this.topic = topic;
        this.eventType = eventType;
        this.payload = payload;
        this.status = Status.PENDING;
        this.retryCount = 0;
        this.createdAt = Instant.now();
    }

    public void markSent() {
        this.status = Status.SENT;
        this.lastError = null;
        this.sentAt = Instant.now();
    }

    public void recordFailure(String errorMessage, int maxRetries) {
        this.retryCount++;
        this.lastError = errorMessage != null && errorMessage.length() > 480
                ? errorMessage.substring(0, 480)
                : errorMessage;
        if (this.retryCount >= maxRetries) {
            this.status = Status.FAILED;
        }
    }

    public UUID getId() {
        return id;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getTopic() {
        return topic;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public Status getStatus() {
        return status;
    }

    public int getRetryCount() {
        return retryCount;
    }
}
