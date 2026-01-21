package com.ecommerce.productcqrs.controller;

import com.ecommerce.productcqrs.command.CreateProductCommand;
import com.ecommerce.productcqrs.command.UpdateProductCommand;
import com.ecommerce.productcqrs.service.ProductCommandService;
import com.ecommerce.productcqrs.write.model.ProductWriteEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Command Controller (Write Side)
 * Handles all write operations (POST, PUT, DELETE)
 */
@RestController
@RequestMapping("/cqrs/products/commands")
public class ProductCommandController {

    @Autowired
    private ProductCommandService commandService;

    /**
     * Create Product (Command)
     * POST /cqrs/products/commands
     */
    @PostMapping
    public ResponseEntity<ProductWriteEntity> createProduct(@RequestBody CreateProductCommand command) {
        ProductWriteEntity product = commandService.createProduct(command);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    /**
     * Update Product (Command)
     * PUT /cqrs/products/commands/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductWriteEntity> updateProduct(
            @PathVariable Long id,
            @RequestBody UpdateProductCommand command) {
        ProductWriteEntity product = commandService.updateProduct(id, command);
        return ResponseEntity.ok(product);
    }

    /**
     * Delete Product (Command)
     * DELETE /cqrs/products/commands/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        commandService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
