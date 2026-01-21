package com.ecommerce.productcqrs.read.repository;

import com.ecommerce.productcqrs.read.model.ProductReadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductReadRepository extends JpaRepository<ProductReadEntity, Long> {
    
    // Optimized queries for read operations
    
    List<ProductReadEntity> findByStatus(String status);
    
    List<ProductReadEntity> findByStockStatus(String stockStatus);
    
    @Query("SELECT p FROM ProductReadEntity p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<ProductReadEntity> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                              @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT p FROM ProductReadEntity p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<ProductReadEntity> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT p FROM ProductReadEntity p WHERE p.stockQuantity > 0 ORDER BY p.price ASC")
    List<ProductReadEntity> findAvailableProductsOrderedByPrice();
    
    @Query("SELECT p FROM ProductReadEntity p WHERE p.stockQuantity <= :threshold")
    List<ProductReadEntity> findLowStockProducts(@Param("threshold") Integer threshold);
}
