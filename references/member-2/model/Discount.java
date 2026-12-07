package com.mycompany.cafeteria.model;

public interface Discount {
    String getName();

    double calculateDiscount(double subtotal);
}
