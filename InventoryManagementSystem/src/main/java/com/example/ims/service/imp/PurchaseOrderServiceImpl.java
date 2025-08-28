package com.example.ims.service.imp;

import com.example.ims.model.PurchaseOrder;
import com.example.ims.model.PurchaseOrderItem;
import com.example.ims.model.Supplier;
import com.example.ims.model.Product;
import com.example.ims.repository.PurchaseOrderRepository;
import com.example.ims.repository.SupplierRepository;
import com.example.ims.repository.ProductRepository;
import com.example.ims.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;
    
    @Override
    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder) {
        // Ensure supplier is managed (attached to session)
        if (purchaseOrder.getSupplier() != null && purchaseOrder.getSupplier().getId() != null) {
            Supplier managedSupplier = supplierRepository.findById(purchaseOrder.getSupplier().getId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
            purchaseOrder.setSupplier(managedSupplier);
        }
        
        // Ensure products are managed in order items
        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            if (item.getProduct() != null && item.getProduct().getId() != null) {
                Product managedProduct = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
                item.setProduct(managedProduct);
            }
            item.setPurchaseOrder(purchaseOrder);
        }
        
        purchaseOrder.setOrderDate(LocalDateTime.now());
        purchaseOrder.setStatus("PENDING");
        
        // Calculate total amount
        double totalAmount = purchaseOrder.getItems().stream()
            .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
            .sum();
        purchaseOrder.setTotalAmount(totalAmount);
        
        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Override
    public Optional<PurchaseOrder> getPurchaseOrderById(Long id) {
        return purchaseOrderRepository.findById(id);
    }

    @Override
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll();
    }

    @Override
    @Transactional
    public PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrder purchaseOrderDetails) {
        return purchaseOrderRepository.findById(id).map(purchaseOrder -> {
            purchaseOrder.setSupplier(purchaseOrderDetails.getSupplier());
            purchaseOrder.setStatus(purchaseOrderDetails.getStatus());
            
            // Clear existing items
            purchaseOrder.getItems().clear();
            
            // Add new items
            for (PurchaseOrderItem item : purchaseOrderDetails.getItems()) {
                item.setPurchaseOrder(purchaseOrder);
                purchaseOrder.getItems().add(item);
            }
            
            // Recalculate total amount
            double totalAmount = purchaseOrder.getItems().stream()
                    .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                    .sum();
            purchaseOrder.setTotalAmount(totalAmount);
            
            return purchaseOrderRepository.save(purchaseOrder);
        }).orElseThrow(() -> new RuntimeException("Purchase Order not found with id: " + id));
    }

    @Override
    @Transactional
    public PurchaseOrder approvePurchaseOrder(Long id, Long approvedBy) {
        return purchaseOrderRepository.findById(id).map(purchaseOrder -> {
            purchaseOrder.setStatus("APPROVED");
            // If you have an approvedBy field, set it here
            return purchaseOrderRepository.save(purchaseOrder);
        }).orElseThrow(() -> new RuntimeException("Purchase Order not found with id: " + id));
    }

    @Override
    @Transactional
    public PurchaseOrder receivePurchaseOrder(Long id, Long receivedBy) {
        return purchaseOrderRepository.findById(id).map(purchaseOrder -> {
            if (!"APPROVED".equals(purchaseOrder.getStatus())) {
                throw new RuntimeException("Only approved purchase orders can be received");
            }
            
            purchaseOrder.setStatus("RECEIVED");
            // If you have a receivedBy field, set it here
            
            // Update product stock quantities
            for (PurchaseOrderItem item : purchaseOrder.getItems()) {
                Product product = item.getProduct();
                if (product != null) {
                    // Fetch the latest product data
                    Product managedProduct = productRepository.findById(product.getId())
                        .orElseThrow(() -> new RuntimeException("Product not found with id: " + product.getId()));
                    
                    int newStock = managedProduct.getStockQuantity() + item.getQuantity();
                    managedProduct.setStockQuantity(newStock);
                    productRepository.save(managedProduct);
                }
            }
            
            return purchaseOrderRepository.save(purchaseOrder);
        }).orElseThrow(() -> new RuntimeException("Purchase Order not found with id: " + id));
    }

    @Override
    public List<PurchaseOrder> getPurchaseOrdersByStatus(String status) {
        return purchaseOrderRepository.findByStatus(status);
    }

    @Override
    public List<PurchaseOrder> getPurchaseOrdersBySupplier(Long supplierId) {
        return purchaseOrderRepository.findBySupplierId(supplierId);
    }
}