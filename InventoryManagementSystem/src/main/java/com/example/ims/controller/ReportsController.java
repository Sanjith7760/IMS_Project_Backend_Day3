package com.example.ims.controller;

import com.example.ims.model.Sale;
import com.example.ims.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reports")
public class ReportsController {
    
    @Autowired
    private SaleRepository saleRepository;
    
    @GetMapping("/sales/daily")
    public List<Sale> getDailySalesReport() {
        return saleRepository.findTodaySales();
    }
    
    @GetMapping("/sales")
    public List<Sale> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        return saleRepository.findBySaleDateBetween(start, end);
    }
    
    @GetMapping("/stock/monthly")
    public List<Sale> getMonthlyStockTrends(
            @RequestParam int year,
            @RequestParam int month) {
        return saleRepository.findByMonth(year, month);
    }
    
    @GetMapping("/top-products")
    public List<Object[]> getTopSellingProducts() {
        // This would require a custom query in the repository
        // For simplicity, we'll return an empty list
        return List.of();
    }
}