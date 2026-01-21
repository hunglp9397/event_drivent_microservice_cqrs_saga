package com.ecommerce.orderhistory.client;

import com.ecommerce.orderhistory.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "order-service", url = "http://localhost:8083")
public interface OrderServiceClient {
    
    @GetMapping("/orders/{id}")
    OrderDTO getOrderById(@PathVariable("id") Long id);
    
    @GetMapping("/orders/user/{userId}")
    List<OrderDTO> getOrdersByUserId(@PathVariable("userId") Long userId);
    
    @GetMapping("/orders")
    List<OrderDTO> getAllOrders();
}
