package com.ecommerce.ordersourcing.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain events for Order aggregate.
 */
public class OrderEvents {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderCreated {
        private Long orderId;
        private Long userId;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemAdded {
        private Long orderId;
        private Long productId;
        private Integer quantity;
        private BigDecimal price;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderConfirmed {
        private Long orderId;
        private LocalDateTime confirmedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderCancelled {
        private Long orderId;
        private String reason;
        private LocalDateTime cancelledAt;
    }
}
