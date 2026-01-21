package com.ecommerce.ordersourcing.eventstore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event Store table for Order aggregate.
 * Each row is an immutable domain event.
 */
@Entity
@Table(
        name = "order_events",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_order_seq", columnNames = {"aggregateId", "sequence"})
        },
        indexes = {
                @Index(name = "idx_order_agg", columnList = "aggregateId"),
                @Index(name = "idx_order_created", columnList = "createdAt")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String aggregateType; // "Order"

    @Column(nullable = false)
    private Long aggregateId; // orderId

    @Column(nullable = false)
    private Long sequence; // 1..N per aggregate

    @Column(nullable = false)
    private String eventType; // "OrderCreated", "OrderItemAdded", ...

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload; // JSON

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (aggregateType == null) {
            aggregateType = "Order";
        }
    }
}
