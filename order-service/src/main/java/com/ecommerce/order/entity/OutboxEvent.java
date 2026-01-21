package com.ecommerce.order.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Outbox Event Entity
 * Stores events that need to be published to Kafka
 * Part of Transactional Outbox Pattern
 */
@Entity
@Table(name = "outbox_events", indexes = {
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String aggregateType; // e.g., "Order"

    @Column(nullable = false)
    private Long aggregateId; // e.g., orderId

    @Column(nullable = false)
    private String eventType; // e.g., "OrderCreated"

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload; // JSON payload

    @Column(nullable = false)
    private String status; // PENDING, PROCESSING, PUBLISHED, FAILED

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime processedAt;

    @Column
    private Integer retryCount;

    @Column(length = 1000)
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
        if (retryCount == null) {
            retryCount = 0;
        }
    }
}
