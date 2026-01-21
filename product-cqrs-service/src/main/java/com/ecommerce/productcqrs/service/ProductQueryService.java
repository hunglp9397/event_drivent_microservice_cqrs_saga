package com.ecommerce.productcqrs.service;

import com.ecommerce.productcqrs.read.model.ProductReadEntity;
import com.ecommerce.productcqrs.read.repository.ProductReadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Query Service (Read Side)
 * Handles all read operations (Queries)
 * Uses optimized read model
 */
@Service
public class ProductQueryService {

    @Autowired
    private ProductReadRepository readRepository;

    /**
     * Get all products
     * Fast read from read model
     */
    public List<ProductReadEntity> getAllProducts() {
        return readRepository.findAll();
    }

    /**
     * Get product by ID
     * Fast read from read model
     */
    public ProductReadEntity getProductById(Long id) {
        return readRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    /**
     * Get products by status
     * Optimized query with index
     */
    public List<ProductReadEntity> getProductsByStatus(String status) {
        return readRepository.findByStatus(status);
    }

    /**
     * Get available products ordered by price
     * Optimized query for common use case
     */
    public List<ProductReadEntity> getAvailableProductsOrderedByPrice() {
        return readRepository.findAvailableProductsOrderedByPrice();
    }

    /**
     * Search products by keyword
     * Full-text search on denormalized searchText
     */
    public List<ProductReadEntity> searchProducts(String keyword) {
        return readRepository.searchByKeyword(keyword);
    }

    /**
     * Get products by price range
     * Optimized query with index on price
     */
    public List<ProductReadEntity> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return readRepository.findByPriceRange(minPrice, maxPrice);
    }

    /**
     * Get low stock products
     * Useful for inventory management
     */
    public List<ProductReadEntity> getLowStockProducts(Integer threshold) {
        return readRepository.findLowStockProducts(threshold);
    }

    /**
     * Get products by stock status
     */
    public List<ProductReadEntity> getProductsByStockStatus(String stockStatus) {
        return readRepository.findByStockStatus(stockStatus);
    }
}
