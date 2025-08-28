package com.example.ims.service;

import com.example.ims.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductService {
    Product createProduct(Product product);
    Optional<Product> getProductById(Long id);
    List<Product> getAllProducts();
    Product updateProduct(Long id, Product productDetails);
    void deleteProduct(Long id);
    List<Product> getLowStockProducts(int threshold);
    List<Product> getProductsBySupplier(Long supplierId);
}