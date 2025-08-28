package com.example.ims.controller;

import com.example.ims.dto.PurchaseOrderRequest;
import com.example.ims.model.PurchaseOrder;
import com.example.ims.model.PurchaseOrderItem;
import com.example.ims.model.Product;
import com.example.ims.model.Supplier;
import com.example.ims.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {
    
    @Autowired
    private PurchaseOrderService purchaseOrderService;
    
    @GetMapping
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderService.getAllPurchaseOrders();
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createPurchaseOrder(@Valid @RequestBody PurchaseOrderRequest request) {
        try {
            PurchaseOrder purchaseOrder = new PurchaseOrder();
            
            // Create supplier with just ID - the service will load the managed entity
            Supplier supplier = new Supplier();
            supplier.setId(request.getSupplierId());
            purchaseOrder.setSupplier(supplier);
            
            // Convert item requests to entities
            List<PurchaseOrderItem> items = request.getItems().stream().map(itemRequest -> {
                PurchaseOrderItem item = new PurchaseOrderItem();
                
                // Create product with just ID - the service will load the managed entity
                Product product = new Product();
                product.setId(itemRequest.getProductId());
                item.setProduct(product);
                
                item.setQuantity(itemRequest.getQuantity());
                item.setUnitPrice(itemRequest.getUnitPrice());
                
                return item;
            }).collect(Collectors.toList());
            
            purchaseOrder.setItems(items);
            
            // Let the service handle the entity management and saving
            PurchaseOrder createdOrder = purchaseOrderService.createPurchaseOrder(purchaseOrder);
            return ResponseEntity.ok(createdOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating purchase order: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PurchaseOrder> approvePurchaseOrder(@PathVariable Long id) {
        try {
            PurchaseOrder approvedOrder = purchaseOrderService.approvePurchaseOrder(id, null);
            return ResponseEntity.ok(approvedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/receive")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PurchaseOrder> receivePurchaseOrder(@PathVariable Long id) {
        try {
            PurchaseOrder receivedOrder = purchaseOrderService.receivePurchaseOrder(id, null);
            return ResponseEntity.ok(receivedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}