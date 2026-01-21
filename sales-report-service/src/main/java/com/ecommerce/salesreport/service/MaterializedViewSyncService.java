package com.ecommerce.salesreport.service;

import com.ecommerce.salesreport.client.OrderServiceClient;
import com.ecommerce.salesreport.client.ProductServiceClient;
import com.ecommerce.salesreport.client.UserServiceClient;
import com.ecommerce.salesreport.entity.DailySalesSummary;
import com.ecommerce.salesreport.entity.SalesReportEntity;
import com.ecommerce.salesreport.repository.DailySalesSummaryRepository;
import com.ecommerce.salesreport.repository.SalesReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to sync materialized views from source services
 * This service demonstrates Materialized View Pattern
 */
@Service
public class MaterializedViewSyncService {

    @Autowired
    private OrderServiceClient orderServiceClient;
    
    @Autowired
    private ProductServiceClient productServiceClient;
    
    @Autowired
    private UserServiceClient userServiceClient;
    
    @Autowired
    private SalesReportRepository salesReportRepository;
    
    @Autowired
    private DailySalesSummaryRepository dailySalesSummaryRepository;

    /**
     * Sync materialized view by processing all orders
     * This method composes data from Order, User, and Product services
     * and stores it in materialized view for fast reads
     */
    @Transactional
    public void syncMaterializedView() {
        System.out.println("Starting materialized view sync at: " + LocalDateTime.now());
        
        try {
            // Step 1: Get all orders from Order Service
            List<Map<String, Object>> orders = orderServiceClient.getAllOrders();
            
            if (orders == null || orders.isEmpty()) {
                System.out.println("No orders found to sync");
                return;
            }

            // Step 2: Process each order and create materialized view entries
            Map<LocalDate, Map<String, Object>> dailySummaries = new HashMap<>();
            
            for (Map<String, Object> order : orders) {
                Long orderId = getLongValue(order, "id");
                Long userId = getLongValue(order, "userId");
                String status = (String) order.get("status");
                LocalDateTime createdAt = parseDateTime(order.get("createdAt"));
                LocalDate orderDate = createdAt.toLocalDate();
                
                // Skip if order is not confirmed
                if (!"CONFIRMED".equals(status)) {
                    continue;
                }

                // Get user information
                Map<String, Object> user = userServiceClient.getUserById(userId);
                String userName = (String) user.get("name");

                // Process order items
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
                if (items != null) {
                    for (Map<String, Object> item : items) {
                        Long productId = getLongValue(item, "productId");
                        Integer quantity = getIntegerValue(item, "quantity");
                        BigDecimal price = getBigDecimalValue(item, "price");

                        // Get product information
                        Map<String, Object> product = productServiceClient.getProductById(productId);
                        String productName = (String) product.get("name");

                        // Create or update materialized view entry
                        SalesReportEntity report = new SalesReportEntity();
                        report.setReportDate(orderDate);
                        report.setProductId(productId);
                        report.setProductName(productName);
                        report.setUserId(userId);
                        report.setUserName(userName);
                        report.setQuantitySold(quantity);
                        report.setTotalRevenue(price.multiply(BigDecimal.valueOf(quantity)));
                        report.setAveragePrice(price);

                        salesReportRepository.save(report);

                        // Aggregate daily summary
                        dailySummaries.computeIfAbsent(orderDate, k -> new HashMap<>());
                        Map<String, Object> dailySummary = dailySummaries.get(orderDate);
                        dailySummary.put("date", orderDate);
                        dailySummary.put("totalOrders", 
                            ((Integer) dailySummary.getOrDefault("totalOrders", 0)) + 1);
                        dailySummary.put("totalItemsSold", 
                            ((Integer) dailySummary.getOrDefault("totalItemsSold", 0)) + quantity);
                        dailySummary.put("totalRevenue", 
                            ((BigDecimal) dailySummary.getOrDefault("totalRevenue", BigDecimal.ZERO))
                                .add(price.multiply(BigDecimal.valueOf(quantity))));
                        
                        Set<Long> customers = (Set<Long>) dailySummary.computeIfAbsent("customers", k -> new HashSet<>());
                        customers.add(userId);
                        
                        Set<Long> products = (Set<Long>) dailySummary.computeIfAbsent("products", k -> new HashSet<>());
                        products.add(productId);
                    }
                }
            }

            // Step 3: Create/update daily summaries
            for (Map.Entry<LocalDate, Map<String, Object>> entry : dailySummaries.entrySet()) {
                LocalDate date = entry.getKey();
                Map<String, Object> summaryData = entry.getValue();
                
                DailySalesSummary summary = dailySalesSummaryRepository.findByReportDate(date)
                    .orElse(new DailySalesSummary());
                
                summary.setReportDate(date);
                summary.setTotalOrders((Integer) summaryData.get("totalOrders"));
                summary.setTotalItemsSold((Integer) summaryData.get("totalItemsSold"));
                summary.setTotalRevenue((BigDecimal) summaryData.get("totalRevenue"));
                summary.setUniqueCustomers(((Set<?>) summaryData.get("customers")).size());
                summary.setUniqueProducts(((Set<?>) summaryData.get("products")).size());
                
                dailySalesSummaryRepository.save(summary);
            }

            System.out.println("Materialized view sync completed at: " + LocalDateTime.now());
            System.out.println("Processed " + orders.size() + " orders");
            
        } catch (Exception e) {
            System.err.println("Error syncing materialized view: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Scheduled job to refresh materialized view every 5 minutes
     * In production, this might be event-driven instead of scheduled
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void scheduledSync() {
        syncMaterializedView();
    }

    // Helper methods
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }

    private Integer getIntegerValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    private BigDecimal getBigDecimalValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return BigDecimal.ZERO;
    }

    private LocalDateTime parseDateTime(Object value) {
        if (value instanceof String) {
            return LocalDateTime.parse(((String) value).replace("Z", ""));
        }
        return LocalDateTime.now();
    }
}
