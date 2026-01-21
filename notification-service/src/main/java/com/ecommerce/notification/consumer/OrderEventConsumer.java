package com.ecommerce.notification.consumer;

import com.ecommerce.notification.event.OrderCreatedEvent;
import com.ecommerce.notification.event.OrderStatusChangedEvent;
import com.ecommerce.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Order Event Consumer
 * Listens to order-related events from Kafka
 */
@Component
public class OrderEventConsumer {

    @Autowired
    private NotificationService notificationService;

    /**
     * Listen to OrderCreatedEvent
     * Topic: order-created
     */
    @KafkaListener(topics = "order-created", groupId = "notification-service")
    public void handleOrderCreated(OrderCreatedEvent event) {
        System.out.println("Received OrderCreatedEvent: " + event.getOrderId());
        
        // Create notification for order created
        String message = String.format(
            "Your order #%d has been created successfully. Total amount: $%,.2f. " +
            "Thank you for your purchase!",
            event.getOrderId(),
            event.getTotalAmount()
        );
        
        notificationService.createNotification(
            event.getUserId(),
            event.getUserEmail(),
            "ORDER_CREATED",
            message
        );
        
        System.out.println("Notification sent for order: " + event.getOrderId());
    }

    /**
     * Listen to OrderStatusChangedEvent
     * Topic: order-status-changed
     */
    @KafkaListener(topics = "order-status-changed", groupId = "notification-service")
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        System.out.println("Received OrderStatusChangedEvent: " + event.getOrderId() + 
                         " - " + event.getOldStatus() + " -> " + event.getNewStatus());
        
        // Create notification for status change
        String message = String.format(
            "Your order #%d status has been updated from %s to %s.",
            event.getOrderId(),
            event.getOldStatus(),
            event.getNewStatus()
        );
        
        notificationService.createNotification(
            event.getUserId(),
            event.getUserEmail(),
            "ORDER_STATUS_CHANGED",
            message
        );
        
        System.out.println("Notification sent for order status change: " + event.getOrderId());
    }
}
