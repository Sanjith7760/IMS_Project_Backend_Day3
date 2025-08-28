package com.example.ims.repository;


import com.example.ims.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findByStockQuantityLessThan(int threshold);

	@Query("SELECT p FROM Product p WHERE p.stockQuantity <= :threshold")
	List<Product> findLowStockProducts(int threshold);

	List<Product> findBySupplierId(Long supplierId);
}
