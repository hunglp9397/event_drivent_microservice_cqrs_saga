package com.ecommerce.order.service;

import com.ecommerce.order.entity.OrderEntity;
import com.ecommerce.order.event.OrderCreatedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Order Event Publisher
 * Publishes events to Kafka topics
 */
@Service
public class OrderEventPublisher {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish OrderCreatedEvent
     */
    public void publishOrderCreated(OrderEntity order, String userEmail, String userName) {
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(order.getId());
        event.setUserId(order.getUserId());
        event.setUserEmail(userEmail);
        event.setUserName(userName);
        event.setTotalAmount(order.getTotalAmount());
        event.setStatus(order.getStatus());
        event.setCreatedAt(order.getCreatedAt());
        
        // Map order items
        event.setItems(order.getItems().stream()
            .map(item -> new OrderCreatedEvent.OrderItemEvent(
                item.getProductId(),
                "Product " + item.getProductId(), // In real scenario, fetch from product service
                item.getQuantity(),
                item.getPrice()
            ))
            .toList());

        kafkaTemplate.send("order-created", event);
        System.out.println("Published OrderCreatedEvent for order: " + order.getId());
    }
}
