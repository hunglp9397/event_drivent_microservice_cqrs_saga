package com.ecommerce.ordersourcing.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order aggregate reconstructed by replaying events.
 * Not persisted as state (events are source of truth).
 */
@Data
public class OrderAggregate {
    private Long id;
    private Long userId;
    private String status; // CREATED, CONFIRMED, CANCELLED
    private LocalDateTime createdAt;

    private final List<OrderItem> items = new ArrayList<>();

    public BigDecimal getTotalAmount() {
        return items.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void apply(Object evt) {
        if (evt instanceof OrderEvents.OrderCreated e) {
            this.id = e.getOrderId();
            this.userId = e.getUserId();
            this.status = "CREATED";
            this.createdAt = e.getCreatedAt();
        } else if (evt instanceof OrderEvents.OrderItemAdded e) {
            this.items.add(new OrderItem(e.getProductId(), e.getQuantity(), e.getPrice()));
        } else if (evt instanceof OrderEvents.OrderConfirmed e) {
            this.status = "CONFIRMED";
        } else if (evt instanceof OrderEvents.OrderCancelled e) {
            this.status = "CANCELLED";
        }
    }

    @Data
    public static class OrderItem {
        private final Long productId;
        private final Integer quantity;
        private final BigDecimal price;
    }
}
