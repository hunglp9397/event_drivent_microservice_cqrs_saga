package com.ecommerce.productcqrs.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain Event - represents a change in the write model
 * This event is published to sync the read model
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductEvent {
    private Long productId;
    private String eventType; // PRODUCT_CREATED, PRODUCT_UPDATED, PRODUCT_DELETED
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private String status;
    private LocalDateTime timestamp;

    public static ProductEvent created(Long id, String sku, String name, String description, 
                                       BigDecimal price, Integer stockQuantity, String status) {
        ProductEvent event = new ProductEvent();
        event.setProductId(id);
        event.setEventType("PRODUCT_CREATED");
        event.setSku(sku);
        event.setName(name);
        event.setDescription(description);
        event.setPrice(price);
        event.setStockQuantity(stockQuantity);
        event.setStatus(status);
        event.setTimestamp(LocalDateTime.now());
        return event;
    }

    public static ProductEvent updated(Long id, String sku, String name, String description,
                                       BigDecimal price, Integer stockQuantity, String status) {
        ProductEvent event = new ProductEvent();
        event.setProductId(id);
        event.setEventType("PRODUCT_UPDATED");
        event.setSku(sku);
        event.setName(name);
        event.setDescription(description);
        event.setPrice(price);
        event.setStockQuantity(stockQuantity);
        event.setStatus(status);
        event.setTimestamp(LocalDateTime.now());
        return event;
    }

    public static ProductEvent deleted(Long id, String sku) {
        ProductEvent event = new ProductEvent();
        event.setProductId(id);
        event.setEventType("PRODUCT_DELETED");
        event.setSku(sku);
        event.setTimestamp(LocalDateTime.now());
        return event;
    }
}
