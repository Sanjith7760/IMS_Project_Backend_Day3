package com.example.ims.service;

import com.example.ims.model.Product;
import java.util.List;
import java.util.Map;

public interface InventoryService {
    List<Product> getAllInventory();
    List<Product> getLowStockProducts(int threshold);
    Product updateStockQuantity(Long productId, int quantity);
    Map<String, Object> getInventorySummary();
    void recordStockChange(Long productId, int oldStock, int newStock, String changeType, Long referenceId, String notes, Long userId);
}