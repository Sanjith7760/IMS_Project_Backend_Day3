package com.example.ims.service.imp;

import com.example.ims.model.Product;
import com.example.ims.model.InventoryAudit;
import com.example.ims.repository.ProductRepository;
import com.example.ims.repository.InventoryAuditRepository;
import com.example.ims.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InventoryAuditRepository inventoryAuditRepository;

    @Override
    public List<Product> getAllInventory() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }

    @Override
    @Transactional
    public Product updateStockQuantity(Long productId, int quantity) {
        return productRepository.findById(productId).map(product -> {
            int oldStock = product.getStockQuantity();
            product.setStockQuantity(quantity);
            Product updatedProduct = productRepository.save(product);
            
            // Record the stock change
            recordStockChange(productId, oldStock, quantity, "ADJUSTMENT", null, 
                    "Manual stock adjustment", null);
            
            return updatedProduct;
        }).orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
    }

    @Override
    public Map<String, Object> getInventorySummary() {
        Map<String, Object> summary = new HashMap<>();
        
        List<Product> allProducts = productRepository.findAll();
        List<Product> lowStockProducts = productRepository.findLowStockProducts(10);
        
        int totalProducts = allProducts.size();
        int totalItemsInStock = allProducts.stream()
                .mapToInt(Product::getStockQuantity)
                .sum();
        double totalInventoryValue = allProducts.stream()
                .mapToDouble(p -> p.getPrice() * p.getStockQuantity())
                .sum();
        
        summary.put("totalProducts", totalProducts);
        summary.put("totalItemsInStock", totalItemsInStock);
        summary.put("totalInventoryValue", totalInventoryValue);
        summary.put("lowStockProducts", lowStockProducts.size());
        summary.put("outOfStockProducts", allProducts.stream()
                .filter(p -> p.getStockQuantity() == 0)
                .count());
        
        return summary;
    }

    @Override
    public void recordStockChange(Long productId, int oldStock, int newStock, 
                                 String changeType, Long referenceId, 
                                 String notes, Long userId) {
        InventoryAudit audit = new InventoryAudit();
        audit.setProductId(productId);
        audit.setOldStock(oldStock);
        audit.setNewStock(newStock);
        audit.setChangeType(changeType);
        audit.setReferenceId(referenceId);
        audit.setNotes(notes);
        audit.setCreatedBy(userId);
        
        inventoryAuditRepository.save(audit);
    }
}