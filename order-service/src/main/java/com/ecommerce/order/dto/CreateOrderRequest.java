package com.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private Long userId;
    private List<OrderItemRequest> items;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class OrderItemRequest {
    private Long productId;
    private Integer quantity;
    
    public Long getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
}
