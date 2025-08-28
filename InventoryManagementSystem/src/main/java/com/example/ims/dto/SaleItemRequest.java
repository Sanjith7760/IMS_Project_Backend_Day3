package com.example.ims.dto;

public class SaleItemRequest {

	private ProductRequest product;
    private int quantity;

    // Getters and Setters
    public ProductRequest getProduct() {
        return product;
    }

    public void setProduct(ProductRequest product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
