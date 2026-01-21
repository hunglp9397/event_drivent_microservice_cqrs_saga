package com.ecommerce.productcqrs.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Command for creating a product
 * Part of CQRS Command side
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductCommand {
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private String status;
}
