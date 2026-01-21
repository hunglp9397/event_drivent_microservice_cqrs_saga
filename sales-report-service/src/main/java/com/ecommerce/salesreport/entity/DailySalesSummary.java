package com.ecommerce.salesreport.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Materialized View for Daily Sales Summary
 * Pre-computed daily aggregated sales data
 */
@Entity
@Table(name = "daily_sales_summary", indexes = {
    @Index(name = "idx_date", columnList = "reportDate")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySalesSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate reportDate;

    @Column(nullable = false)
    private Integer totalOrders;

    @Column(nullable = false)
    private Integer totalItemsSold;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalRevenue;

    @Column(nullable = false)
    private Integer uniqueCustomers;

    @Column(nullable = false)
    private Integer uniqueProducts;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}
