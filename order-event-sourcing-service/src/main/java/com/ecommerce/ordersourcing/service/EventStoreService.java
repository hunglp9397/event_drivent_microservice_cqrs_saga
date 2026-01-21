package com.ecommerce.ordersourcing.service;

import com.ecommerce.ordersourcing.eventstore.OrderEventEntity;
import com.ecommerce.ordersourcing.eventstore.OrderEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Low-level Event Store operations: append + load stream.
 */
@Service
public class EventStoreService {

    @Autowired
    private OrderEventRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public void append(Long aggregateId, String eventType, Object event) {
        long nextSeq = repository.findMaxSequence(aggregateId).orElse(0L) + 1L;
        try {
            OrderEventEntity row = new OrderEventEntity();
            row.setAggregateType("Order");
            row.setAggregateId(aggregateId);
            row.setSequence(nextSeq);
            row.setEventType(eventType);
            row.setPayload(objectMapper.writeValueAsString(event));
            repository.save(row);
        } catch (Exception e) {
            throw new RuntimeException("Failed to append event to store", e);
        }
    }

    public List<OrderEventEntity> loadStream(Long aggregateId) {
        return repository.findByAggregateIdOrderBySequenceAsc(aggregateId);
    }
}
