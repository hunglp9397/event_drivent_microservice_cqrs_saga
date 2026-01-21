package com.ecommerce.productcqrs.write.repository;

import com.ecommerce.productcqrs.write.model.ProductWriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductWriteRepository extends JpaRepository<ProductWriteEntity, Long> {
    Optional<ProductWriteEntity> findBySku(String sku);
}
