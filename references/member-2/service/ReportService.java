package com.mycompany.cafeteria.service;

import com.mycompany.cafeteria.exception.InvalidInputException;
import com.mycompany.cafeteria.model.Order;
import com.mycompany.cafeteria.model.OrderItem;
import com.mycompany.cafeteria.model.User;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportService {
    public String buildReportSummary(User actor, List<Order> allOrders) {
        if (actor == null || !actor.isActive() || !actor.canManageMenu()) {
            throw new InvalidInputException("Only an active admin can view reports.");
        }
        int paidCount = 0;
        double revenue = 0;
        Map<String, Integer> quantities = new HashMap<>();
        if (allOrders != null) {
            for (Order order : allOrders) {
                if (order == null || !order.isPaid()) {
                    continue;
                }
                paidCount++;
                revenue += order.getFinalTotal();
                for (OrderItem item : order.getItems()) {
                    String name = item.getProductName();
                    int previousQuantity = quantities.getOrDefault(name, 0);
                    int newQuantity = previousQuantity + item.getQuantity();
                    quantities.put(name, newQuantity);
                }
            }
        }
        String bestName = null;
        int bestQuantity = 0;
        StringBuilder breakdown = new StringBuilder();
        Map<String, Integer> sortedQuantities = new TreeMap<>(quantities);
        for (Map.Entry<String, Integer> entry : sortedQuantities.entrySet()) {
            String name = entry.getKey();
            int quantity = entry.getValue();
            if (quantity > bestQuantity) {
                bestName = name;
                bestQuantity = quantity;
            }
            breakdown.append(name).append(": ").append(quantity).append('\n');
        }
        revenue = Math.round(revenue * 100.0) / 100.0;
        String bestSeller = "none";
        if (bestName != null) {
            bestSeller = bestName + " (" + bestQuantity + " units)";
        }
        return String.format(Locale.US, "=== SALES REPORT ===%nPaid orders: %d%n"
                + "Total revenue: EGP %.2f%nBest seller: %s%n%s", paidCount, revenue, bestSeller, breakdown);
    }
}
