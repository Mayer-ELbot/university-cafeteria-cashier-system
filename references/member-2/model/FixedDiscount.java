package com.mycompany.cafeteria.model;

import com.mycompany.cafeteria.exception.InvalidInputException;

public class FixedDiscount implements Discount {
    private final String name;
    private final double amount;

    public FixedDiscount(String name, double amount) {
        if (name == null || name.isBlank() || name.contains(",") || !Double.isFinite(amount) || amount <= 0) {
            throw new InvalidInputException("Enter a discount name and a positive amount.");
        }
        this.name = name.trim();
        this.amount = amount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return Math.min(amount, Math.max(0, subtotal));
    }
}
