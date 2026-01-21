package com.ecommerce.salesreport.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "order-service", url = "http://localhost:8083")
public interface OrderServiceClient {
    
    @GetMapping("/orders")
    List<Map<String, Object>> getAllOrders();
    
    @GetMapping("/orders/user/{userId}")
    List<Map<String, Object>> getOrdersByUserId(@PathVariable("userId") Long userId);
}
