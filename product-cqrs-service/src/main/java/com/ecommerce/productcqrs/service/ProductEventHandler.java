package com.ecommerce.productcqrs.service;

import com.ecommerce.productcqrs.event.ProductEvent;
import com.ecommerce.productcqrs.read.model.ProductReadEntity;
import com.ecommerce.productcqrs.read.repository.ProductReadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Event Handler
 * Listens to ProductEvents and updates the read model
 * This keeps read model in sync with write model
 */
@Component
public class ProductEventHandler {

    @Autowired
    private ProductReadRepository readRepository;

    /**
     * Handle PRODUCT_CREATED event
     * Create read model projection
     */
    @EventListener
    @Transactional
    public void handleProductCreated(ProductEvent event) {
        if ("PRODUCT_CREATED".equals(event.getEventType())) {
            ProductReadEntity readEntity = new ProductReadEntity();
            readEntity.setId(event.getProductId());
            readEntity.setSku(event.getSku());
            readEntity.setName(event.getName());
            readEntity.setDescription(event.getDescription());
            readEntity.setPrice(event.getPrice());
            readEntity.setPriceDisplay(formatPrice(event.getPrice()));
            readEntity.setStockQuantity(event.getStockQuantity());
            readEntity.setStockStatus(calculateStockStatus(event.getStockQuantity()));
            readEntity.setStatus(event.getStatus());
            readEntity.setSearchText(generateSearchText(event.getName(), event.getDescription()));
            readEntity.setCreatedAt(event.getTimestamp());
            readEntity.setUpdatedAt(event.getTimestamp());

            readRepository.save(readEntity);
            System.out.println("Read model updated for product: " + event.getProductId());
        }
    }

    /**
     * Handle PRODUCT_UPDATED event
     * Update read model projection
     */
    @EventListener
    @Transactional
    public void handleProductUpdated(ProductEvent event) {
        if ("PRODUCT_UPDATED".equals(event.getEventType())) {
            ProductReadEntity readEntity = readRepository.findById(event.getProductId())
                .orElse(new ProductReadEntity());

            readEntity.setId(event.getProductId());
            readEntity.setSku(event.getSku());
            readEntity.setName(event.getName());
            readEntity.setDescription(event.getDescription());
            readEntity.setPrice(event.getPrice());
            readEntity.setPriceDisplay(formatPrice(event.getPrice()));
            readEntity.setStockQuantity(event.getStockQuantity());
            readEntity.setStockStatus(calculateStockStatus(event.getStockQuantity()));
            readEntity.setStatus(event.getStatus());
            readEntity.setSearchText(generateSearchText(event.getName(), event.getDescription()));
            readEntity.setUpdatedAt(event.getTimestamp());

            readRepository.save(readEntity);
            System.out.println("Read model updated for product: " + event.getProductId());
        }
    }

    /**
     * Handle PRODUCT_DELETED event
     * Delete from read model
     */
    @EventListener
    @Transactional
    public void handleProductDeleted(ProductEvent event) {
        if ("PRODUCT_DELETED".equals(event.getEventType())) {
            readRepository.deleteById(event.getProductId());
            System.out.println("Read model deleted for product: " + event.getProductId());
        }
    }

    // Helper methods for denormalization
    
    private String formatPrice(BigDecimal price) {
        if (price == null) return "$0.00";
        return "$" + price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
    }

    private String calculateStockStatus(Integer stockQuantity) {
        if (stockQuantity == null || stockQuantity == 0) {
            return "OUT_OF_STOCK";
        } else if (stockQuantity <= 10) {
            return "LOW_STOCK";
        } else {
            return "IN_STOCK";
        }
    }

    private String generateSearchText(String name, String description) {
        if (name == null) name = "";
        if (description == null) description = "";
        return (name + " " + description).toLowerCase().trim();
    }
}
