package com.example.ims.service;

import com.example.ims.model.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierService {
    Supplier createSupplier(Supplier supplier);
    Optional<Supplier> getSupplierById(Long id);
    List<Supplier> getAllSuppliers();
    Supplier updateSupplier(Long id, Supplier supplierDetails);
    void deleteSupplier(Long id);
}