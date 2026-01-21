package com.ecommerce.orderhistory.controller;

import com.ecommerce.orderhistory.dto.OrderHistoryDTO;
import com.ecommerce.orderhistory.service.OrderHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for Order History API
 * Demonstrates API Composition Pattern - aggregates data from multiple services
 */
@RestController
@RequestMapping("/order-history")
public class OrderHistoryController {

    @Autowired
    private OrderHistoryService orderHistoryService;

    /**
     * Get detailed order history by order ID
     * This endpoint composes data from:
     * - Order Service (order details)
     * - User Service (user information)
     * - Product Service (product details for each item)
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderHistoryDTO> getOrderHistory(@PathVariable Long orderId) {
        OrderHistoryDTO history = orderHistoryService.getOrderHistory(orderId);
        return ResponseEntity.ok(history);
    }

    /**
     * Get all order history for a user
     * Demonstrates composing multiple orders with user and product details
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderHistoryDTO>> getUserOrderHistory(@PathVariable Long userId) {
        List<OrderHistoryDTO> historyList = orderHistoryService.getUserOrderHistory(userId);
        return ResponseEntity.ok(historyList);
    }
}
