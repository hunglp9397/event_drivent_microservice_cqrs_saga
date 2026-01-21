package com.ecommerce.productcqrs.service;

import com.ecommerce.productcqrs.command.CreateProductCommand;
import com.ecommerce.productcqrs.command.UpdateProductCommand;
import com.ecommerce.productcqrs.event.ProductEvent;
import com.ecommerce.productcqrs.write.model.ProductWriteEntity;
import com.ecommerce.productcqrs.write.repository.ProductWriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Command Service (Write Side)
 * Handles all write operations (Commands)
 * Publishes events to sync read model
 */
@Service
public class ProductCommandService {

    @Autowired
    private ProductWriteRepository writeRepository;
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * Create Product Command
     * Writes to write database and publishes event
     */
    @Transactional
    public ProductWriteEntity createProduct(CreateProductCommand command) {
        // Check if SKU already exists
        if (writeRepository.findBySku(command.getSku()).isPresent()) {
            throw new RuntimeException("Product with SKU " + command.getSku() + " already exists");
        }

        // Create product in write model
        ProductWriteEntity product = new ProductWriteEntity();
        product.setSku(command.getSku());
        product.setName(command.getName());
        product.setDescription(command.getDescription());
        product.setPrice(command.getPrice());
        product.setStockQuantity(command.getStockQuantity());
        product.setStatus(command.getStatus() != null ? command.getStatus() : "ACTIVE");

        ProductWriteEntity savedProduct = writeRepository.save(product);

        // Publish event to sync read model
        ProductEvent event = ProductEvent.created(
            savedProduct.getId(),
            savedProduct.getSku(),
            savedProduct.getName(),
            savedProduct.getDescription(),
            savedProduct.getPrice(),
            savedProduct.getStockQuantity(),
            savedProduct.getStatus()
        );
        eventPublisher.publishEvent(event);

        return savedProduct;
    }

    /**
     * Update Product Command
     * Updates write database and publishes event
     */
    @Transactional
    public ProductWriteEntity updateProduct(Long id, UpdateProductCommand command) {
        ProductWriteEntity product = writeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // Update fields
        if (command.getName() != null) {
            product.setName(command.getName());
        }
        if (command.getDescription() != null) {
            product.setDescription(command.getDescription());
        }
        if (command.getPrice() != null) {
            product.setPrice(command.getPrice());
        }
        if (command.getStockQuantity() != null) {
            product.setStockQuantity(command.getStockQuantity());
        }
        if (command.getStatus() != null) {
            product.setStatus(command.getStatus());
        }

        ProductWriteEntity updatedProduct = writeRepository.save(product);

        // Publish event to sync read model
        ProductEvent event = ProductEvent.updated(
            updatedProduct.getId(),
            updatedProduct.getSku(),
            updatedProduct.getName(),
            updatedProduct.getDescription(),
            updatedProduct.getPrice(),
            updatedProduct.getStockQuantity(),
            updatedProduct.getStatus()
        );
        eventPublisher.publishEvent(event);

        return updatedProduct;
    }

    /**
     * Delete Product Command
     * Deletes from write database and publishes event
     */
    @Transactional
    public void deleteProduct(Long id) {
        ProductWriteEntity product = writeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        String sku = product.getSku();
        writeRepository.delete(product);

        // Publish event to sync read model
        ProductEvent event = ProductEvent.deleted(id, sku);
        eventPublisher.publishEvent(event);
    }
}
