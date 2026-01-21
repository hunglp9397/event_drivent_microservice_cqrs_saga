package com.ecommerce.ordersourcing.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderView {
    private Long orderId;
    private Long userId;
    private String status;
    private LocalDateTime createdAt;
    private BigDecimal totalAmount;
    private List<Item> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long productId;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subtotal;
    }
}
