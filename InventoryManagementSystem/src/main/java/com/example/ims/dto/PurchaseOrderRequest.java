package com.example.ims.dto;


import lombok.Data;
import java.util.List;

@Data
public class PurchaseOrderRequest {
    private Long supplierId;
    private List<PurchaseOrderItemRequest> items;
    
    @Data
    public static class PurchaseOrderItemRequest {
        private Long productId;
        private Integer quantity;
        private Double unitPrice;
        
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
		public Double getUnitPrice() {
			return unitPrice;
		}
		public void setUnitPrice(Double unitPrice) {
			this.unitPrice = unitPrice;
		}
		
		// Helper method to calculate total
        public Double getTotal() {
            return unitPrice * quantity;
        }
        
        
    }

	public Long getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(Long supplierId) {
		this.supplierId = supplierId;
	}

	public List<PurchaseOrderItemRequest> getItems() {
		return items;
	}

	public void setItems(List<PurchaseOrderItemRequest> items) {
		this.items = items;
	}
    
    
}