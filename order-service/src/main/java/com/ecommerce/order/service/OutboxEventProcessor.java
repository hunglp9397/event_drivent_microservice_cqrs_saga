package com.ecommerce.order.service;

import com.ecommerce.order.entity.OutboxEvent;
import com.ecommerce.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Outbox Event Processor
 * Polls outbox table and publishes events to Kafka
 * Ensures reliable event publishing
 */
@Component
public class OutboxEventProcessor {

    @Autowired
    private OutboxEventRepository outboxEventRepository;
    
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Process pending events from outbox
     * Runs periodically (every 5 seconds)
     * In production, consider using Change Data Capture (CDC) for better performance
     */
    @Scheduled(fixedRate = 5000) // Every 5 seconds
    @Transactional
    public void processOutboxEvents() {
        try {
            // Find pending events with pessimistic lock
            List<OutboxEvent> pendingEvents = outboxEventRepository.findPendingEvents();
            
            if (pendingEvents.isEmpty()) {
                return;
            }

            System.out.println("Processing " + pendingEvents.size() + " outbox events...");

            for (OutboxEvent event : pendingEvents) {
                try {
                    // Mark as processing
                    outboxEventRepository.markAsProcessing(event.getId());

                    // Determine topic from event type
                    String topic = determineTopic(event.getEventType());

                    // Parse payload (assume it's already JSON string)
                    Object payload = objectMapper.readValue(event.getPayload(), Object.class);

                    // Publish to Kafka
                    kafkaTemplate.send(topic, payload)
                        .whenComplete((result, ex) -> {
                            if (ex != null) {
                                // If Kafka send fails, mark as failed
                                outboxEventRepository.markAsFailed(event.getId(), ex.getMessage());
                            }
                        });
                    
                    // Wait for send to complete (in production, use async properly)
                    try {
                        Thread.sleep(100); // Small delay to ensure send completes
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    // Mark as published (only if no exception)
                    // Note: In production, use proper async callback or transactional outbox pattern with CDC
                    outboxEventRepository.markAsPublished(event.getId());

                    System.out.println("Published event " + event.getId() + " (" + event.getEventType() + 
                                     ") to topic: " + topic);

                } catch (Exception e) {
                    System.err.println("Failed to publish event " + event.getId() + ": " + e.getMessage());
                    
                    // Mark as failed
                    outboxEventRepository.markAsFailed(event.getId(), e.getMessage());

                    // In production, implement exponential backoff for retries
                    if (event.getRetryCount() >= 5) {
                        System.err.println("Event " + event.getId() + " exceeded max retries, marking as failed");
                        // Could send to dead letter queue or alert
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing outbox events: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retry failed events
     * Runs less frequently (every 30 seconds)
     */
    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Transactional
    public void retryFailedEvents() {
        try {
            List<OutboxEvent> failedEvents = outboxEventRepository.findFailedEventsForRetry();
            
            if (failedEvents.isEmpty()) {
                return;
            }

            System.out.println("Retrying " + failedEvents.size() + " failed events...");

            for (OutboxEvent event : failedEvents) {
                // Reset status to PENDING for retry
                event.setStatus("PENDING");
                outboxEventRepository.save(event);
            }
        } catch (Exception e) {
            System.err.println("Error retrying failed events: " + e.getMessage());
        }
    }

    /**
     * Determine Kafka topic from event type
     */
    private String determineTopic(String eventType) {
        switch (eventType) {
            case "OrderCreated":
                return "order-created";
            case "OrderStatusChanged":
                return "order-status-changed";
            case "ProductStockLow":
                return "product-stock-low";
            default:
                throw new IllegalArgumentException("Unknown event type: " + eventType);
        }
    }
}
