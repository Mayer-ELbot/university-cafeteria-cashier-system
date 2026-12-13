/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package  cafeteria.model;

import  cafeteria.exception.InvalidOrderStateException;
import cafeteria.model.Order;
import cafeteria.model.OrderItem;
import java.util.List;
import java.util.Locale;

public final class Receipt {

    // Composition
    private final Order order;

    private final int estimatedWaitMinutes;

    // Constructor
    public Receipt(Order order, int estimatedWaitMinutes) {

        if (order == null || !order.isPaid()) {
            throw new InvalidOrderStateException(
                "A receipt needs a paid order."
            );
        }

        this.order = order;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    // Getters
    public double getFinalTotal() {
        return order.getFinalTotal();
    }

    public int getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    // Format Receipt
    public String formatReceipt() {

        StringBuilder text = new StringBuilder(
            "===== CAFETERIA RECEIPT =====\n"
        );

        text.append("Order: ")
            .append(order.getOrderNumber()).append('\n');

        text.append("Date: ")
            .append(order.getOrderDate()).append('\n');

        text.append("Cashier: ")
            .append(order.getCashierUsername()).append('\n');

        for (OrderItem item : order.getItems()) {

            text.append(String.format(Locale.US,
                "%s x%d @ %.2f = %.2f%n",
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
            ));
        }

        text.append(String.format(Locale.US,
            "Subtotal: EGP %.2f%n",
            order.calculateSubtotal()
        ));

        text.append(String.format(Locale.US,
            "Discount (%s): -%.2f%n",
            order.getDiscountName(),
            order.getDiscountAmount()
        ));

        text.append(String.format(Locale.US,
            "TOTAL: EGP %.2f%n",
            order.getFinalTotal()
        ));

        text.append("Payment: ")
            .append(order.getPaymentSummary()).append('\n');

        text.append("Estimated wait: ")
            .append(estimatedWaitMinutes)
            .append(" min (estimate only)");

        return text.toString();
    }
}
