package com.ecommerce.order.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * OrderCreatedEventPayload
 * Payload for OrderCreated event stored in outbox
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEventPayload {
    private Long orderId;
    private Long userId;
    private String userEmail;
    private String userName;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemPayload> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemPayload {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
    }
}
