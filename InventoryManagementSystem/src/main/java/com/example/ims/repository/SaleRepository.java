package com.example.ims.repository;

import com.example.ims.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
	 List<Sale> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);
	    
	    @Query("SELECT s FROM Sale s WHERE DATE(s.saleDate) = CURRENT_DATE")
	    List<Sale> findTodaySales();
	    
	    @Query("SELECT s FROM Sale s WHERE YEAR(s.saleDate) = :year AND MONTH(s.saleDate) = :month")
	    List<Sale> findByMonth(int year, int month);
}