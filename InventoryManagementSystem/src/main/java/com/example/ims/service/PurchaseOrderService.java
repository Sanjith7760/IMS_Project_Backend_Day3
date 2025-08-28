package com.example.ims.service;

import com.example.ims.model.PurchaseOrder;
import java.util.List;
import java.util.Optional;

public interface PurchaseOrderService {
    PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder);
    Optional<PurchaseOrder> getPurchaseOrderById(Long id);
    List<PurchaseOrder> getAllPurchaseOrders();
    PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrder purchaseOrderDetails);
    PurchaseOrder approvePurchaseOrder(Long id, Long approvedBy);
    PurchaseOrder receivePurchaseOrder(Long id, Long receivedBy);
    List<PurchaseOrder> getPurchaseOrdersByStatus(String status);
    List<PurchaseOrder> getPurchaseOrdersBySupplier(Long supplierId);
}