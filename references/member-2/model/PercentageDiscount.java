package com.mycompany.cafeteria.model;

import com.mycompany.cafeteria.exception.InvalidInputException;

public class PercentageDiscount implements Discount {
    private final String name;
    private final double percentage;

    public PercentageDiscount(String name, double percentage) {
        if (name == null || name.isBlank() || name.contains(",") || !Double.isFinite(percentage)
                || percentage <= 0 || percentage > 100) {
            throw new InvalidInputException("Enter a discount name and a percentage above 0 and at most 100.");
        }
        this.name = name.trim();
        this.percentage = percentage;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal <= 0) {
            return 0.0;
        }
        double raw = Math.round(subtotal * percentage / 100.0 * 100.0) / 100.0;
        return Math.min(raw, subtotal);
    }
}
