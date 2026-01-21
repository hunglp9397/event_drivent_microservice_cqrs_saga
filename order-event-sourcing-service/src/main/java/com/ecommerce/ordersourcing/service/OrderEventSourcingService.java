package com.ecommerce.ordersourcing.service;

import com.ecommerce.ordersourcing.api.dto.CreateOrderCommand;
import com.ecommerce.ordersourcing.api.dto.OrderView;
import com.ecommerce.ordersourcing.domain.OrderAggregate;
import com.ecommerce.ordersourcing.domain.OrderEvents;
import com.ecommerce.ordersourcing.eventstore.OrderEventEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service: translates commands -> events, stores events, rebuilds aggregate for queries.
 */
@Service
public class OrderEventSourcingService {

    @Autowired
    private EventStoreService eventStore;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public Long createOrder(CreateOrderCommand cmd) {
        // simplistic ID generation: use epoch millis (demo only)
        long orderId = System.currentTimeMillis();

        eventStore.append(orderId, "OrderCreated",
                new OrderEvents.OrderCreated(orderId, cmd.getUserId(), LocalDateTime.now()));

        if (cmd.getItems() != null) {
            for (CreateOrderCommand.Item item : cmd.getItems()) {
                eventStore.append(orderId, "OrderItemAdded",
                        new OrderEvents.OrderItemAdded(orderId, item.getProductId(), item.getQuantity(), item.getPrice()));
            }
        }

        eventStore.append(orderId, "OrderConfirmed",
                new OrderEvents.OrderConfirmed(orderId, LocalDateTime.now()));

        return orderId;
    }

    public OrderView getOrder(Long orderId) {
        OrderAggregate agg = rebuild(orderId);
        return toView(agg);
    }

    public List<OrderEventEntity> getEventStream(Long orderId) {
        return eventStore.loadStream(orderId);
    }

    private OrderAggregate rebuild(Long orderId) {
        List<OrderEventEntity> stream = eventStore.loadStream(orderId);
        if (stream.isEmpty()) {
            throw new RuntimeException("Order not found: " + orderId);
        }

        OrderAggregate agg = new OrderAggregate();
        for (OrderEventEntity e : stream) {
            agg.apply(deserialize(e));
        }
        return agg;
    }

    private Object deserialize(OrderEventEntity e) {
        try {
            return switch (e.getEventType()) {
                case "OrderCreated" -> objectMapper.readValue(e.getPayload(), OrderEvents.OrderCreated.class);
                case "OrderItemAdded" -> objectMapper.readValue(e.getPayload(), OrderEvents.OrderItemAdded.class);
                case "OrderConfirmed" -> objectMapper.readValue(e.getPayload(), OrderEvents.OrderConfirmed.class);
                case "OrderCancelled" -> objectMapper.readValue(e.getPayload(), OrderEvents.OrderCancelled.class);
                default -> throw new IllegalArgumentException("Unknown eventType: " + e.getEventType());
            };
        } catch (Exception ex) {
            throw new RuntimeException("Failed to deserialize event payload", ex);
        }
    }

    private OrderView toView(OrderAggregate agg) {
        List<OrderView.Item> items = agg.getItems().stream()
                .map(i -> new OrderView.Item(
                        i.getProductId(),
                        i.getQuantity(),
                        i.getPrice(),
                        i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))
                ))
                .collect(Collectors.toList());

        return new OrderView(
                agg.getId(),
                agg.getUserId(),
                agg.getStatus(),
                agg.getCreatedAt(),
                agg.getTotalAmount(),
                items
        );
    }
}
