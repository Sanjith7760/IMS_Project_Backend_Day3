package com.example.ims.dto;

import lombok.Data;
import java.util.List;

@Data
public class SaleDTO {
    private String customer; // Match your entity field name
    private String contactInfo; // Match your entity field name
    private List<SaleItemDTO> items;
    
    
    
    @Data
    public static class SaleItemDTO {
        private Long productId;
        private Integer quantity;
        private Double price;
        
		public Long getProductId() {
			return productId;
		}
		public void setProductId(Long productId) {
			this.productId = productId;
		}
		public Integer getQuantity() {
			return quantity;
		}
		public void setQuantity(Integer quantity) {
			this.quantity = quantity;
		}
		public Double getPrice() {
			return price;
		}
		public void setPrice(Double price) {
			this.price = price;
		}
        
        
    }



	public String getCustomer() {
		return customer;
	}



	public void setCustomer(String customer) {
		this.customer = customer;
	}



	public String getContactInfo() {
		return contactInfo;
	}



	public void setContactInfo(String contactInfo) {
		this.contactInfo = contactInfo;
	}



	public List<SaleItemDTO> getItems() {
		return items;
	}



	public void setItems(List<SaleItemDTO> items) {
		this.items = items;
	}
    
	 @Data
	    public static class ProductDTO {
	        private Long id;
	    }
    
}