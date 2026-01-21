package com.ecommerce.productcqrs.read.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Read Model (Query Side)
 * Optimized for read operations
 * Denormalized for fast queries
 * This is a projection of the write model
 */
@Entity
@Table(name = "products_read", indexes = {
    @Index(name = "idx_name", columnList = "name"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_price", columnList = "price"),
    @Index(name = "idx_stock", columnList = "stockQuantity")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductReadEntity {
    @Id
    private Long id; // Same ID as write model

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    // Denormalized: Full description for quick access
    @Column(length = 2000)
    private String description;

    // Denormalized: Price formatted for display
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Denormalized: Price display string
    @Column(nullable = false)
    private String priceDisplay; // e.g., "$150.00"

    @Column(nullable = false)
    private Integer stockQuantity;

    // Denormalized: Stock status string
    @Column(nullable = false)
    private String stockStatus; // IN_STOCK, LOW_STOCK, OUT_OF_STOCK

    @Column(nullable = false)
    private String status;

    // Denormalized: Searchable text
    @Column(length = 3000)
    private String searchText; // name + description for full-text search

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Denormalized: Category (could be from separate service)
    private String category;

    // Denormalized: Tags for filtering
    private String tags;
}
