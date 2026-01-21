package com.ecommerce.orderhistory.service;

import com.ecommerce.orderhistory.client.OrderServiceClient;
import com.ecommerce.orderhistory.client.ProductServiceClient;
import com.ecommerce.orderhistory.client.UserServiceClient;
import com.ecommerce.orderhistory.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service demonstrates API Composition Pattern
 * Aggregates data from multiple services (User, Product, Order) into a single response
 */
@Service
public class OrderHistoryService {

    @Autowired
    private OrderServiceClient orderServiceClient;
    
    @Autowired
    private UserServiceClient userServiceClient;
    
    @Autowired
    private ProductServiceClient productServiceClient;

    /**
     * Get detailed order history by order ID
     * Composes data from Order, User, and Product services
     */
    public OrderHistoryDTO getOrderHistory(Long orderId) {
        // Step 1: Get order from Order Service
        OrderDTO order = orderServiceClient.getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found: " + orderId);
        }

        // Step 2: Get user information from User Service
        UserDTO user = userServiceClient.getUserById(order.getUserId());
        
        // Step 3: Compose order items with product details from Product Service
        List<OrderHistoryItemDTO> orderItems = order.getItems().stream()
            .map(orderItem -> {
                // Fetch product details from Product Service
                ProductDTO product = productServiceClient.getProductById(orderItem.getProductId());
                
                OrderHistoryItemDTO historyItem = new OrderHistoryItemDTO();
                historyItem.setId(orderItem.getId());
                historyItem.setProductId(product.getId());
                historyItem.setProductName(product.getName());
                historyItem.setProductDescription(product.getDescription());
                historyItem.setQuantity(orderItem.getQuantity());
                historyItem.setUnitPrice(orderItem.getPrice());
                historyItem.setSubtotal(
                    orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()))
                );
                
                return historyItem;
            })
            .collect(Collectors.toList());

        // Step 4: Calculate total amount
        BigDecimal totalAmount = orderItems.stream()
            .map(OrderHistoryItemDTO::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Step 5: Compose final response
        OrderHistoryDTO history = new OrderHistoryDTO();
        history.setOrderId(order.getId());
        history.setOrderDate(order.getCreatedAt());
        history.setStatus(order.getStatus());
        history.setTotalAmount(totalAmount);
        
        // Compose user information
        OrderHistoryDTO.UserInfo userInfo = new OrderHistoryDTO.UserInfo();
        userInfo.setUserId(user.getId());
        userInfo.setUserName(user.getName());
        userInfo.setUserEmail(user.getEmail());
        userInfo.setUserAddress(user.getAddress());
        history.setUserInfo(userInfo);
        
        history.setItems(orderItems);

        return history;
    }

    /**
     * Get order history list for a user
     * Demonstrates composing multiple orders with user and product details
     */
    public List<OrderHistoryDTO> getUserOrderHistory(Long userId) {
        // Step 1: Get all orders for user from Order Service
        List<OrderDTO> orders = orderServiceClient.getOrdersByUserId(userId);
        
        // Step 2: Get user information once (optimization)
        UserDTO user = userServiceClient.getUserById(userId);
        
        // Step 3: Compose each order with product details
        return orders.stream()
            .map(order -> {
                // Compose order items with product details
                List<OrderHistoryItemDTO> orderItems = order.getItems().stream()
                    .map(orderItem -> {
                        ProductDTO product = productServiceClient.getProductById(orderItem.getProductId());
                        
                        OrderHistoryItemDTO historyItem = new OrderHistoryItemDTO();
                        historyItem.setId(orderItem.getId());
                        historyItem.setProductId(product.getId());
                        historyItem.setProductName(product.getName());
                        historyItem.setProductDescription(product.getDescription());
                        historyItem.setQuantity(orderItem.getQuantity());
                        historyItem.setUnitPrice(orderItem.getPrice());
                        historyItem.setSubtotal(
                            orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()))
                        );
                        
                        return historyItem;
                    })
                    .collect(Collectors.toList());

                // Calculate total
                BigDecimal totalAmount = orderItems.stream()
                    .map(OrderHistoryItemDTO::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Compose order history
                OrderHistoryDTO history = new OrderHistoryDTO();
                history.setOrderId(order.getId());
                history.setOrderDate(order.getCreatedAt());
                history.setStatus(order.getStatus());
                history.setTotalAmount(totalAmount);
                
                // Add user information
                OrderHistoryDTO.UserInfo userInfo = new OrderHistoryDTO.UserInfo();
                userInfo.setUserId(user.getId());
                userInfo.setUserName(user.getName());
                userInfo.setUserEmail(user.getEmail());
                userInfo.setUserAddress(user.getAddress());
                history.setUserInfo(userInfo);
                
                history.setItems(orderItems);

                return history;
            })
            .collect(Collectors.toList());
    }
}
