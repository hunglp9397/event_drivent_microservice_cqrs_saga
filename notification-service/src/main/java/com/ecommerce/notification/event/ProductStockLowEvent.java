package com.ecommerce.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Domain Event: ProductStockLow
 * Published when product stock is low
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockLowEvent {
    private Long productId;
    private String productName;
    private Integer currentStock;
    private Integer threshold;
    private LocalDateTime timestamp;
}
