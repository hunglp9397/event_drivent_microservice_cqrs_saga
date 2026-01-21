package com.ecommerce.salesreport.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySalesSummaryDTO {
    private Long id;
    private LocalDate reportDate;
    private Integer totalOrders;
    private Integer totalItemsSold;
    private BigDecimal totalRevenue;
    private Integer uniqueCustomers;
    private Integer uniqueProducts;
}
