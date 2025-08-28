package com.example.ims.controller;

import com.example.ims.dto.SaleDTO;
import com.example.ims.dto.SaleDTO.SaleItemDTO;
import com.example.ims.model.Product;
import com.example.ims.model.Sale;
import com.example.ims.model.SaleItem;
import com.example.ims.repository.ProductRepository;
import com.example.ims.repository.SaleRepository;
import com.example.ims.service.SaleService;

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
@RequestMapping("/api/sales")
public class SalesController {
    
	 @Autowired
	    private SaleService saleService;
    
	 @PostMapping
	 @PreAuthorize("hasRole('SALES')")
	 public ResponseEntity<?> createSale(@RequestBody SaleDTO saleRequest) {
	     try {
	         Sale sale = new Sale();
	         
	         // Set customer info
	         sale.setCustomerName(saleRequest.getCustomer());
	         sale.setCustomerContact(saleRequest.getContactInfo());
	         
	         // Set sale date
	         sale.setSaleDate(LocalDateTime.now());
	         
	         // Convert item requests to entities
	         if (saleRequest.getItems() != null) {
	             for (SaleItemDTO itemRequest : saleRequest.getItems()) {
	                 SaleItem item = new SaleItem();
	                 
	                 // Set product ID directly
	                 Product product = new Product();
	                 product.setId(itemRequest.getProductId());
	                 item.setProduct(product);
	                 
	                 item.setQuantity(itemRequest.getQuantity());
	                 item.setPrice(itemRequest.getPrice());
	                 
	                 // Calculate item total
	                 item.setTotal(itemRequest.getPrice() * itemRequest.getQuantity());
	                 
	                 // Set the sale reference
	                 item.setSale(sale);
	                 
	                 // Add item to sale
	                 sale.addItem(item);
	             }
	         }
	         
	         // Calculate total amount
	         double totalAmount = sale.getItems().stream()
	             .mapToDouble(item -> item.getTotal())
	             .sum();
	         sale.setTotalAmount(totalAmount);
	         
	         Sale createdSale = saleService.createSale(sale);
	         return ResponseEntity.ok(createdSale);
	     } catch (Exception e) {
	         return ResponseEntity.badRequest().body("Error creating sale: " + e.getMessage());
	     }
	 }
    
    @GetMapping("/history")
    public List<Sale> getSalesHistory() {
        return saleService.getAllSales();
    }
}