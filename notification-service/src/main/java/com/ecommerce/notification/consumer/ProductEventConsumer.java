package com.ecommerce.notification.consumer;

import com.ecommerce.notification.event.ProductStockLowEvent;
import com.ecommerce.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Product Event Consumer
 * Listens to product-related events from Kafka
 */
@Component
public class ProductEventConsumer {

    @Autowired
    private NotificationService notificationService;

    /**
     * Listen to ProductStockLowEvent
     * Topic: product-stock-low
     */
    @KafkaListener(topics = "product-stock-low", groupId = "notification-service")
    public void handleProductStockLow(ProductStockLowEvent event) {
        System.out.println("Received ProductStockLowEvent: " + event.getProductId() + 
                         " - Stock: " + event.getCurrentStock());
        
        // Create notification for admin/warehouse manager
        String message = String.format(
            "Product '%s' (ID: %d) stock is low. Current stock: %d (Threshold: %d). " +
            "Please consider restocking.",
            event.getProductName(),
            event.getProductId(),
            event.getCurrentStock(),
            event.getThreshold()
        );
        
        // For simplicity, using userId=0 for admin notifications
        notificationService.createNotification(
            0L, // Admin user ID
            "admin@ecommerce.com",
            "STOCK_LOW",
            message
        );
        
        System.out.println("Stock low notification sent for product: " + event.getProductId());
    }
}
