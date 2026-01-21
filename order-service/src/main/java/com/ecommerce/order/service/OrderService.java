package com.ecommerce.order.service;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.entity.OrderEntity;
import com.ecommerce.order.entity.OrderItemEntity;
import com.ecommerce.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderEventPublisher eventPublisher;
    
    @Autowired
    private OutboxEventService outboxEventService;

    private final WebClient webClient;

    public OrderService() {
        this.webClient = WebClient.builder().build();
    }

    public OrderEntity createOrder(CreateOrderRequest request) {
        // Validate user exists
        validateUser(request.getUserId());

        // Calculate total and validate products
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (var item : request.getItems()) {
            ProductInfo productInfo = getProductInfo(item.getProductId());
            validateStock(item.getProductId(), item.getQuantity());
            totalAmount = totalAmount.add(
                productInfo.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        // Create order
        OrderEntity order = new OrderEntity();
        order.setUserId(request.getUserId());
        order.setStatus("PENDING");
        order.setTotalAmount(totalAmount);

        List<OrderItemEntity> items = request.getItems().stream()
            .map(item -> {
                ProductInfo productInfo = getProductInfo(item.getProductId());
                OrderItemEntity orderItem = new OrderItemEntity();
                orderItem.setOrder(order);
                orderItem.setProductId(item.getProductId());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setPrice(productInfo.getPrice());
                return orderItem;
            })
            .collect(Collectors.toList());

        order.setItems(items);

        // Reduce stock (in real scenario, this should be done in a transaction with saga)
        for (var item : request.getItems()) {
            reduceStock(item.getProductId(), item.getQuantity());
        }

        order.setStatus("CONFIRMED");
        return orderRepository.save(order);
    }

    public OrderEntity getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    public List<OrderEntity> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<OrderEntity> getAllOrders() {
        return orderRepository.findAll();
    }

    private void validateUser(Long userId) {
        webClient.get()
            .uri("http://localhost:8081/users/" + userId)
            .retrieve()
            .bodyToMono(String.class)
            .onErrorMap(error -> new RuntimeException("User not found: " + userId))
            .block();
    }

    private ProductInfo getProductInfo(Long productId) {
        return webClient.get()
            .uri("http://localhost:8082/products/" + productId)
            .retrieve()
            .bodyToMono(ProductInfo.class)
            .block();
    }

    private void validateStock(Long productId, Integer quantity) {
        ProductInfo product = getProductInfo(productId);
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product: " + productId);
        }
    }

    private void reduceStock(Long productId, Integer quantity) {
        // In a real scenario, this would be an API call to product service
        // For now, we'll just log it
        System.out.println("Reducing stock for product " + productId + " by " + quantity);
    }

    private static class ProductInfo {
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer stockQuantity;

        public Long getId() { return id; }
        public String getName() { return name; }
        public BigDecimal getPrice() { return price; }
        public Integer getStockQuantity() { return stockQuantity; }
        
        public void setId(Long id) { this.id = id; }
        public void setName(String name) { this.name = name; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    }
    
    private static class UserInfo {
        private Long id;
        private String name;
        private String email;
        private String address;
        
        public String getName() { return name; }
        public String getEmail() { return email; }
        public void setName(String name) { this.name = name; }
        public void setEmail(String email) { this.email = email; }
    }
    
    private UserInfo getUserInfo(Long userId) {
        Map<String, Object> user = webClient.get()
            .uri("http://localhost:8081/users/" + userId)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
        
        if (user == null) {
            throw new RuntimeException("User not found: " + userId);
        }
        
        UserInfo userInfo = new UserInfo();
        userInfo.setName((String) user.get("name"));
        userInfo.setEmail((String) user.get("email"));
        return userInfo;
    }
}
