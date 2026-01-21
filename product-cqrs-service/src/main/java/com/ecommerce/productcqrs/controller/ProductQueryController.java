package com.ecommerce.productcqrs.controller;

import com.ecommerce.productcqrs.read.model.ProductReadEntity;
import com.ecommerce.productcqrs.service.ProductQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Query Controller (Read Side)
 * Handles all read operations (GET)
 * Uses optimized read model
 */
@RestController
@RequestMapping("/cqrs/products/queries")
public class ProductQueryController {

    @Autowired
    private ProductQueryService queryService;

    /**
     * Get all products (Query)
     * GET /cqrs/products/queries
     */
    @GetMapping
    public ResponseEntity<List<ProductReadEntity>> getAllProducts() {
        List<ProductReadEntity> products = queryService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get product by ID (Query)
     * GET /cqrs/products/queries/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductReadEntity> getProductById(@PathVariable Long id) {
        ProductReadEntity product = queryService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Get products by status (Query)
     * GET /cqrs/products/queries/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProductReadEntity>> getProductsByStatus(@PathVariable String status) {
        List<ProductReadEntity> products = queryService.getProductsByStatus(status);
        return ResponseEntity.ok(products);
    }

    /**
     * Get available products ordered by price (Query)
     * GET /cqrs/products/queries/available/price
     */
    @GetMapping("/available/price")
    public ResponseEntity<List<ProductReadEntity>> getAvailableProductsOrderedByPrice() {
        List<ProductReadEntity> products = queryService.getAvailableProductsOrderedByPrice();
        return ResponseEntity.ok(products);
    }

    /**
     * Search products (Query)
     * GET /cqrs/products/queries/search?keyword=...
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductReadEntity>> searchProducts(@RequestParam String keyword) {
        List<ProductReadEntity> products = queryService.searchProducts(keyword);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products by price range (Query)
     * GET /cqrs/products/queries/price?minPrice=...&maxPrice=...
     */
    @GetMapping("/price")
    public ResponseEntity<List<ProductReadEntity>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<ProductReadEntity> products = queryService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }

    /**
     * Get low stock products (Query)
     * GET /cqrs/products/queries/low-stock?threshold=...
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductReadEntity>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {
        List<ProductReadEntity> products = queryService.getLowStockProducts(threshold);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products by stock status (Query)
     * GET /cqrs/products/queries/stock-status/{stockStatus}
     */
    @GetMapping("/stock-status/{stockStatus}")
    public ResponseEntity<List<ProductReadEntity>> getProductsByStockStatus(
            @PathVariable String stockStatus) {
        List<ProductReadEntity> products = queryService.getProductsByStockStatus(stockStatus);
        return ResponseEntity.ok(products);
    }
}
