package com.mycompany.cafeteria.model;

import com.mycompany.cafeteria.exception.InvalidInputException;

public class OrderItem {
    private final String productId;
    private final String productName;
    private final double unitPrice;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new InvalidInputException("Product is required.");
        }
        this.productId = product.getProductId();
        this.productName = product.getName();
        this.unitPrice = product.getPrice();
        validateDetails(productId, productName, unitPrice);
        this.quantity = requireQuantity(quantity);
    }

    public OrderItem(OrderItem other) {
        if (other == null) {
            throw new InvalidInputException("Order item is required.");
        }
        this.productId = other.getProductId();
        this.productName = other.getProductName();
        this.unitPrice = other.getUnitPrice();
        this.quantity = other.getQuantity();
    }

    public OrderItem(String productId, String productName, double unitPrice, int quantity) {
        validateDetails(productId, productName, unitPrice);
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = requireQuantity(quantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = requireQuantity(quantity);
    }

    public double getLineTotal() {
        return Math.round(unitPrice * quantity * 100.0) / 100.0;
    }

    private static void validateDetails(String productId, String productName, double unitPrice) {
        if (productId == null || productId.isBlank() || productName == null || productName.isBlank()
                || !Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new InvalidInputException("Invalid order item details.");
        }
    }

    private static int requireQuantity(int quantity) {
        if (quantity < 1 || quantity > 100) {
            throw new InvalidInputException("Quantity must be between 1 and 100.");
        }
        return quantity;
    }
}
