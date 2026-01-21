package com.ecommerce.order.service;

import com.ecommerce.order.entity.OutboxEvent;
import com.ecommerce.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Outbox Event Service
 * Handles saving events to outbox table
 * Part of Transactional Outbox Pattern
 */
@Service
public class OutboxEventService {

    @Autowired
    private OutboxEventRepository outboxEventRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Save event to outbox table
     * This is called within the same transaction as business logic
     * Ensures atomicity: if business logic fails, event is not saved
     */
    @Transactional
    public void saveToOutbox(String aggregateType, Long aggregateId, 
                            String eventType, Object eventPayload) {
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setAggregateType(aggregateType);
            outboxEvent.setAggregateId(aggregateId);
            outboxEvent.setEventType(eventType);
            outboxEvent.setPayload(objectMapper.writeValueAsString(eventPayload));
            outboxEvent.setStatus("PENDING");

            outboxEventRepository.save(outboxEvent);
            System.out.println("Event saved to outbox: " + eventType + " for " + aggregateType + ":" + aggregateId);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event payload", e);
        }
    }
}
