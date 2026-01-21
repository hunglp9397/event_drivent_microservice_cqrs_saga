package com.ecommerce.salesreport.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesReportDTO {
    private Long id;
    private LocalDate reportDate;
    private Long productId;
    private String productName;
    private Long userId;
    private String userName;
    private Integer quantitySold;
    private BigDecimal totalRevenue;
    private BigDecimal averagePrice;
}
