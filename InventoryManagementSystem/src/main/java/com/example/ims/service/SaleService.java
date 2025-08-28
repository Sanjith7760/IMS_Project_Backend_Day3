package com.example.ims.service;

import com.example.ims.model.Sale;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleService {
    Sale createSale(Sale sale);
    Optional<Sale> getSaleById(Long id);
    List<Sale> getAllSales();
    List<Sale> getSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<Sale> getTodaySales();
    List<Sale> getSalesByMonth(int year, int month);
    double getTotalSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate);
}