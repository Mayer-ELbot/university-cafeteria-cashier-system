package cafeteria.model;

import cafeteria.exception.InvalidInputException;
import cafeteria.exception.InvalidOrderStateException;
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

    public Order(User cashier){
        if(cashier == null || !cashier.isActive() || !cashier.canOperateCashier()){
            throw new InvalidInputException("An active cashier is required.");
        }
        orderNumber = "ORD-" + nextOrderNumber++;
        cashierUsername = cashier.getUsername();
        orderDate = LocalDate.now().toString();
        status = OrderStatus.NEW;
        discountName = "None";
        paymentSummary = "";
    }
    public Order(String orderNumber, String cashierUsername, String orderDate, OrderStatus status, boolean paid, String discountName, double discountAmount, double finalTotal, String paymentSummary, List<OrderItem> loadedItems){
        if(!hasValidOrderNumber(orderNumber) || cashierUsername == null || cashierUsername.isBlank() || orderDate == null || orderDate.isBlank() || status == null){
            throw new InvalidInputException("Invalid saved order details.");
        }
        if(!Double.isFinite(discountAmount) || discountAmount < 0 || !Double.isFinite(finalTotal) || finalTotal < 0){
            throw new InvalidInputException("Invalid saved order amounts.");
        }
        if(paid && (status == OrderStatus.NEW || loadedItems == null || loadedItems.isEmpty())){
            throw new InvalidInputException("Paid orders need items and a status after NEW.");
        }
        if(!paid && status != OrderStatus.NEW){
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
        if(loadedItems != null){
            for(OrderItem item : loadedItems){ items.add(new OrderItem(item)); }
        }
        setNextOrderNumber(orderNumberNumber(orderNumber) + 1);
    }
    public static void setNextOrderNumber(int nextNumber){
        nextOrderNumber = Math.max(nextOrderNumber, nextNumber);
    }
    private static boolean hasValidOrderNumber(String value){
        return value != null && value.matches("ORD-[1-9][0-9]*");
    }
    private static int orderNumberNumber(String value){
        return Integer.parseInt(value.substring(4));
    }
    public String getOrderNumber(){ return orderNumber; }
    public String getDisplayOrderNumber(){ return "Order " + getOrderId(); }
    public boolean matchesOrderNumber(String value){
        if(value == null){ return false; }
        String clean = value.trim();
        if(clean.equalsIgnoreCase(orderNumber)){ return true; }
        clean = clean.replaceFirst("(?i)^(order|اوردر|أوردر)\\s*", "").trim();
        clean = clean.replaceFirst("(?i)^ord-?", "").trim();
        try{ return Integer.parseInt(clean) == getOrderId(); }
        catch(NumberFormatException e){ return false; }
    }
    public String getCashierUsername(){ return cashierUsername; }
    public String getOrderDate(){ return orderDate; }
    public OrderStatus getStatus(){ return status; }
    public boolean isPaid(){ return paid; }
    public String getDiscountName(){ return discountName; }
    public double getDiscountAmount(){ return discountAmount; }
    public double getFinalTotal(){
        if(paid){ return finalTotal; }
        return calculateFinalTotal();
    }
    public String getPaymentSummary(){ return paymentSummary; }
    public List<OrderItem> getItems(){
        ArrayList<OrderItem> copy = new ArrayList<>();
        for(OrderItem item : items){ copy.add(new OrderItem(item)); }
        return List.copyOf(copy);
    }
    public boolean isEmpty(){ return items.isEmpty(); }
    public void addItem(Product product){
        addItem(product, 1);
    }
    public void addItem(Product product, int quantity){
        ensureEditable();
        if(product == null || !product.isAvailable()){
            throw new InvalidInputException("Product is unavailable.");
        }
        for(OrderItem item : items){
            if(item.getProductId().equalsIgnoreCase(product.getProductId())){
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }
    public void addItem(OrderItem item){
        ensureEditable();
        if(item == null){ throw new InvalidInputException("Order item is required."); }
        items.add(new OrderItem(item));
    }
    public void updateQuantity(String productId, int quantity){
        ensureEditable();
        requireItem(productId).setQuantity(quantity);
    }
    public void removeItem(String productId){
        ensureEditable();
        items.remove(requireItem(productId));
    }
    public double calculateSubtotal(){
        double total = 0;
        for(OrderItem item : items){ total += item.getLineTotal(); }
        return Math.round(total * 100.0) / 100.0;
    }
    public void applyDiscountSnapshot(String name, double amount){
        ensureEditable();
        if(name == null || name.isBlank() || name.contains(",") || !Double.isFinite(amount)){
            throw new InvalidInputException("Invalid discount.");
        }
        discountName = name.trim();
        discountAmount = Math.round(Math.min(calculateSubtotal(), Math.max(0, amount)) * 100.0) / 100.0;
        finalTotal = Math.round((calculateSubtotal() - discountAmount) * 100.0) / 100.0;
    }
    public double calculateFinalTotal(){
        return Math.round(Math.max(0, calculateSubtotal() - discountAmount) * 100.0) / 100.0;
    }
    public void confirmPayment(String summary){
        ensureEditable();
        if(items.isEmpty()){
            throw new InvalidOrderStateException("An empty order cannot be paid.");
        }
        finalTotal = calculateFinalTotal();
        paymentSummary = summary == null ? "" : summary;
        paid = true;
        transitionStatus(OrderStatus.QUEUED);
    }
    public void markPaid(String paymentSummary){
        confirmPayment(paymentSummary);
    }
    public void transitionStatus(OrderStatus next){
        if(!paid || !status.canTransitionTo(next)){
            throw new InvalidOrderStateException("Cannot change order status from " + status + " to " + next + ".");
        }
        status = next;
    }
    public int getOrderId(){ return orderNumberNumber(orderNumber); }
    public double getTotal(){ return calculateFinalTotal(); }
    public void setStatus(OrderStatus status){ transitionStatus(status); }
    public void markAsPaid(){ markPaid("Paid"); }
    private OrderItem findItem(String productId){
        if(productId == null){ return null; }
        for(OrderItem item : items){
            if(item.getProductId().equalsIgnoreCase(productId.trim())){ return item; }
        }
        return null;
    }
    private OrderItem requireItem(String productId){
        OrderItem item = findItem(productId);
        if(item == null){ throw new InvalidInputException("Order item not found."); }
        return item;
    }
    private void ensureEditable(){
        if(paid || status != OrderStatus.NEW){
            throw new InvalidOrderStateException("A paid or queued order cannot be changed.");
        }
    }
}
