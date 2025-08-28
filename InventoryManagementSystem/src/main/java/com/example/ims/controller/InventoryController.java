package com.example.ims.controller;

import com.example.ims.model.Product;
import com.example.ims.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    @Autowired
    private ProductRepository productRepository;
    
    @GetMapping
    public List<Product> getInventory() {
        return productRepository.findAll();
    }
    
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts(10); // Threshold of 10
    }
    
    @PutMapping("/{productId}")
    public ResponseEntity<Product> updateStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        return productRepository.findById(productId)
            .map(product -> {
                product.setStockQuantity(quantity);
                return ResponseEntity.ok(productRepository.save(product));
            })
            .orElse(ResponseEntity.notFound().build());
    }
}