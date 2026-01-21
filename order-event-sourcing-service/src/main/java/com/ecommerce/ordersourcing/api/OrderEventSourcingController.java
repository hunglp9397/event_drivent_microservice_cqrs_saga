package com.ecommerce.ordersourcing.api;

import com.ecommerce.ordersourcing.api.dto.CreateOrderCommand;
import com.ecommerce.ordersourcing.api.dto.OrderView;
import com.ecommerce.ordersourcing.eventstore.OrderEventEntity;
import com.ecommerce.ordersourcing.service.OrderEventSourcingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Event Sourcing demo endpoints:
 * - Commands: create order => append events
 * - Queries: rebuild order by replaying events
 * - Debug: view raw event stream
 */
@RestController
@RequestMapping("/event-sourcing/orders")
public class OrderEventSourcingController {

    @Autowired
    private OrderEventSourcingService service;

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreateOrderCommand cmd) {
        Long orderId = service.createOrder(cmd);
        return new ResponseEntity<>(Map.of("orderId", orderId), HttpStatus.CREATED);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> get(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.getOrder(orderId));
    }

    @GetMapping("/{orderId}/events")
    public ResponseEntity<List<OrderEventEntity>> stream(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.getEventStream(orderId));
    }
}
