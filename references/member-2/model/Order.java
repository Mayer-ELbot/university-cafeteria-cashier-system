package com.mycompany.cafeteria.model;

import com.mycompany.cafeteria.exception.InvalidInputException;
import com.mycompany.cafeteria.exception.InvalidOrderStateException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private static int nextOrderNumber = 1;

    private final String orderNumber;
    private final String cashierUsername;
    private final String orderDate;
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private OrderStatus status;
    private boolean paid;
    private String discountName;
    private double discountAmount;
    private double finalTotal;
    private String paymentSummary;

    public Order(User cashier) {
        if (cashier == null || !cashier.isActive() || !cashier.canOperateCashier()) {
            throw new InvalidInputException("An active cashier is required.");
        }
        orderNumber = "ORD-" + nextOrderNumber++;
        cashierUsername = cashier.getUsername();
        orderDate = LocalDate.now().toString();
        status = OrderStatus.NEW;
        discountName = "None";
        paymentSummary = "";
    }

    public Order(String orderNumber, String cashierUsername, String orderDate,
            OrderStatus status, boolean paid, String discountName, double discountAmount,
            double finalTotal, String paymentSummary, List<OrderItem> loadedItems) {
        if (!hasValidOrderNumber(orderNumber)
                || cashierUsername == null || cashierUsername.isBlank()
                || orderDate == null || orderDate.isBlank() || status == null) {
            throw new InvalidInputException("Invalid saved order details.");
        }
        if (!Double.isFinite(discountAmount) || discountAmount < 0
                || !Double.isFinite(finalTotal) || finalTotal < 0) {
            throw new InvalidInputException("Invalid saved order amounts.");
        }
        if (paid && (status == OrderStatus.NEW || loadedItems == null || loadedItems.isEmpty())) {
            throw new InvalidInputException("Paid orders need items and a status after NEW.");
        }
        if (!paid && status != OrderStatus.NEW) {
            throw new InvalidInputException("An unpaid order must still be NEW.");
        }
        this.orderNumber = orderNumber;
        this.cashierUsername = cashierUsername;
        this.orderDate = orderDate;
        this.status = status;
        this.paid = paid;
        this.discountName = discountName == null ? "None" : discountName;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        this.paymentSummary = paymentSummary == null ? "" : paymentSummary;
        if (loadedItems != null) {
            for (OrderItem item : loadedItems) {
                items.add(new OrderItem(item));
            }
        }
    }

    public static void setNextOrderNumber(int nextNumber) {
        nextOrderNumber = Math.max(nextOrderNumber, nextNumber);
    }

    private static boolean hasValidOrderNumber(String orderNumber) {
        int firstDigit = "ORD-".length();
        if (orderNumber == null || !orderNumber.startsWith("ORD-") || orderNumber.length() <= firstDigit) {
            return false;
        }
        if (orderNumber.charAt(firstDigit) == '0') {
            return false;
        }
        for (int i = firstDigit; i < orderNumber.length(); i++) {
            char digit = orderNumber.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    public void addItem(Product product) {
        addItem(product, 1);
    }

    public void addItem(Product product, int quantity) {
        requireEditable();
        if (product == null || !product.isAvailable()) {
            throw new InvalidInputException("Product is unavailable.");
        }
        OrderItem incoming = new OrderItem(product, quantity);
        OrderItem existing = findItem(incoming.getProductId());
        if (existing == null) {
            items.add(incoming);
        } else {
            existing.setQuantity(existing.getQuantity() + quantity);
        }
    }

    public void updateQuantity(String productId, int quantity) {
        requireEditable();
        requireItem(productId).setQuantity(quantity);
    }

    public void removeItem(String productId) {
        requireEditable();
        items.remove(requireItem(productId));
    }

    public double calculateSubtotal() {
        double subtotal = 0;
        for (OrderItem item : items) {
            subtotal += item.getLineTotal();
        }
        return round2(subtotal);
    }

    public void applyDiscountSnapshot(String name, double amount) {
        requireEditable();
        if (name == null || name.isBlank() || name.contains(",") || !Double.isFinite(amount)) {
            throw new InvalidInputException("Invalid discount.");
        }
        discountName = name.trim();
        discountAmount = round2(Math.min(calculateSubtotal(), Math.max(0, amount)));
        finalTotal = calculateFinalTotal();
    }

    public double calculateFinalTotal() {
        return Math.max(0, round2(calculateSubtotal() - discountAmount));
    }

    public void confirmPayment(String summary) {
        requireEditable();
        if (items.isEmpty()) {
            throw new InvalidOrderStateException("An empty order cannot be paid.");
        }
        finalTotal = calculateFinalTotal();
        paymentSummary = summary == null ? "" : summary;
        paid = true;
        transitionStatus(OrderStatus.QUEUED);
    }

    public void transitionStatus(OrderStatus next) {
        if (!paid || !status.canTransitionTo(next)) {
            throw new InvalidOrderStateException("Cannot move from " + status + " to " + next);
        }
        status = next;
    }

    public List<OrderItem> getItems() {
        ArrayList<OrderItem> copies = new ArrayList<>();
        for (OrderItem item : items) {
            copies.add(new OrderItem(item));
        }
        return List.copyOf(copies);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCashierUsername() {
        return cashierUsername;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getDiscountName() {
        return discountName;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getFinalTotal() {
        if (paid) {
            return finalTotal;
        }
        return calculateFinalTotal();
    }

    public String getPaymentSummary() {
        return paymentSummary;
    }

    private void requireEditable() {
        if (paid || status != OrderStatus.NEW) {
            throw new InvalidOrderStateException("Order is locked.");
        }
    }

    private OrderItem findItem(String productId) {
        if (productId == null) {
            return null;
        }
        String requestedId = productId.trim();
        for (OrderItem item : items) {
            if (item.getProductId().equalsIgnoreCase(requestedId)) {
                return item;
            }
        }
        return null;
    }

    private OrderItem requireItem(String productId) {
        OrderItem item = findItem(productId);
        if (item == null) {
            throw new InvalidInputException("Item not found in this order.");
        }
        return item;
    }

    private static double round2(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
