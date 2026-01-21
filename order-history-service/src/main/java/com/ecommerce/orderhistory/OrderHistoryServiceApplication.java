package com.ecommerce.orderhistory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class OrderHistoryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderHistoryServiceApplication.class, args);
    }
}
