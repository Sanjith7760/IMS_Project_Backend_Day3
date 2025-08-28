package com.example.ims.service.imp;

import com.example.ims.model.Sale;
import com.example.ims.model.SaleItem;
import com.example.ims.model.Product;
import com.example.ims.repository.SaleRepository;
import com.example.ims.repository.ProductRepository;
import com.example.ims.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SaleServiceImpl implements SaleService {

    @Autowired
    private SaleRepository saleRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public Sale createSale(Sale sale) {
        sale.setSaleDate(LocalDateTime.now());
        
        // Calculate total amount and update product stock
        double totalAmount = 0;
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            if (product != null && product.getId() != null) {
                // Load the managed product from database
                Product managedProduct = productRepository.findById(product.getId())
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + product.getId()));
                
                // Get current stock (handle null values)
                int currentStock = managedProduct.getStockQuantity() != null ? managedProduct.getStockQuantity() : 0;
                
                // Check if enough stock is available
                if (currentStock < item.getQuantity()) {
                    throw new RuntimeException("Insufficient stock for product: " + managedProduct.getName() + 
                                             ". Available: " + currentStock + ", Requested: " + item.getQuantity());
                }
                
                // Update product stock
                int newStock = currentStock - item.getQuantity();
                managedProduct.setStockQuantity(newStock);
                productRepository.save(managedProduct);
                
                // Calculate item total
                double itemTotal = item.getPrice() * item.getQuantity();
                item.setTotal(itemTotal);
                totalAmount += itemTotal;
                
                // CRITICAL: Set the sale reference in each item
                item.setSale(sale);
            }
        }
        
        sale.setTotalAmount(totalAmount);
        return saleRepository.save(sale);
    }

    @Override
    public Optional<Sale> getSaleById(Long id) {
        return saleRepository.findById(id);
    }

    @Override
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Override
    public List<Sale> getSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return saleRepository.findBySaleDateBetween(startDate, endDate);
    }

    @Override
    public List<Sale> getTodaySales() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        return saleRepository.findBySaleDateBetween(startOfDay, endOfDay);
    }

    @Override
    public List<Sale> getSalesByMonth(int year, int month) {
        return saleRepository.findByMonth(year, month);
    }

    @Override
    public double getTotalSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Sale> sales = saleRepository.findBySaleDateBetween(startDate, endDate);
        return sales.stream()
                .mapToDouble(Sale::getTotalAmount)
                .sum();
    }
}