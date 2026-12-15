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
// checks the cashier ,create new order , and sets the default values.
    public Order(User cashier){
        if(cashier == null || !cashier.isActive() || !cashier.canOperateCashier()){
            throw new InvalidInputException("An active cashier is required");
        }
        orderNumber = "ORD-" + nextOrderNumber++;
        cashierUsername = cashier.getUsername();
        orderDate = LocalDate.now().toString();
        status = OrderStatus.NEW;
        discountName = "None";
        paymentSummary = "";
    }
 // this constructor loads an old order with its saved information,it takes the order details and the items from a previous order
    public Order(String orderNumber, String cashierUsername, String orderDate, OrderStatus status, boolean paid, String discountName, double discountAmount, double finalTotal, String paymentSummary, List<OrderItem> loadedItems){
        
        // check that the main order information is not missing or wrong
        if(!hasValidOrderNumber(orderNumber) || cashierUsername == null || cashierUsername.isBlank() || orderDate == null || orderDate.isBlank() || status == null){
            throw new InvalidInputException("Invalid saved order details");
        }
        // check that the discount and total values are valid and not negative
        if(!Double.isFinite(discountAmount) || discountAmount < 0 || !Double.isFinite(finalTotal) || finalTotal < 0){
            throw new InvalidInputException("Invalid saved order amounts.");
        }
        // a paid order must have items and cannot have NEW status
        if(paid && (status == OrderStatus.NEW || loadedItems == null || loadedItems.isEmpty())){
            throw new InvalidInputException("Paid orders need items and a status after NEW");
        }
         // an unpaid order must always have NEW status
        if(!paid && status != OrderStatus.NEW){
            throw new InvalidInputException("An unpaid order must still be NEW");
        }
         // save the order info inside the current object
        this.orderNumber = orderNumber;
        this.cashierUsername = cashierUsername;
        this.orderDate = orderDate;
        this.status = status;
        this.paid = paid;
        this.discountName = discountName == null ? "None" : discountName;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        // if there is no payment summary, keep it empty
        if (paymentSummary == null) {
         this.paymentSummary = "";
          } else {
          this.paymentSummary = paymentSummary;
          }
        // check if the saved items list is not empty
        if(loadedItems != null){
            // go through all the saved items one by one , create a copy of each item and add it to the new list
            for(OrderItem item : loadedItems){ items.add(new OrderItem(item)); }
        }
          // update the next order number to avoid using the same number again
        setNextOrderNumber(orderNumberNumber(orderNumber) + 1);
    }
    // updates the next order number
    public static void setNextOrderNumber(int nextNumber){
        nextOrderNumber = Math.max(nextOrderNumber, nextNumber);
    }
    // check if the order number format is valid.
    private static boolean hasValidOrderNumber(String value){
        return value != null && value.matches("ORD-[1-9][0-9]*");
    }
    // get the numeric ID from the order number
    private static int orderNumberNumber(String value){
        return Integer.parseInt(value.substring(4));
    }
    // return the order info
    public String getOrderNumber(){
        return orderNumber; 
    }
    public String getDisplayOrderNumber(){
        return "Order " + getOrderId(); 
    }
    
    public boolean matchesOrderNumber(String value) {

    if (value == null) {
        return false;
    }

    String clean = value.trim();

    // check if the input matches the full order number
    if (clean.equalsIgnoreCase(orderNumber)) {
        return true;
    }

    // remove the word Order if it exists
    if (clean.toLowerCase().startsWith("order")) {
        clean = clean.substring(5).trim();
    }

    // remove ORD if it exists
    if (clean.toLowerCase().startsWith("ord")) {
        clean = clean.substring(3).trim();

        if (clean.startsWith("-")) {
            clean = clean.substring(1).trim();
        }
    }

    // compare the number with the current order ID
    try {
        return Integer.parseInt(clean) == getOrderId();
    } catch (NumberFormatException e) {
        return false;
    }
}    //   return order info
    public String getCashierUsername(){ 
        return cashierUsername; }
    public String getOrderDate(){
        return orderDate; }
    public OrderStatus getStatus(){ 
        return status; }
    public boolean isPaid(){
        return paid; }
    public String getDiscountName(){
        return discountName; }
    public double getDiscountAmount(){
        return discountAmount; }
    public double getFinalTotal(){
        if(paid){ return finalTotal; }
        return calculateFinalTotal();
    }
    
    public String getPaymentSummary(){
        return paymentSummary; }
    public List<OrderItem> getItems(){
        ArrayList<OrderItem> copy = new ArrayList<>();
        for(OrderItem item : items){ 
            copy.add(new OrderItem(item)); }
        return List.copyOf(copy);
    }
    public boolean isEmpty(){
        return items.isEmpty(); }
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
        if(item == null){ throw new InvalidInputException("Order item is required"); }
        items.add(new OrderItem(item));
    }
    // update the quantity of an existing item
    public void updateQuantity(String productId, int quantity){
        ensureEditable();
        requireItem(productId).setQuantity(quantity);
    }
    public void removeItem(String productId){
        ensureEditable();
        items.remove(requireItem(productId));
    }
    // ؤalc the total price before discount
    public double calculateSubtotal(){
        double total = 0;
        for(OrderItem item : items){ total += item.getLineTotal(); }
        return Math.round(total * 100.0) / 100.0;
    }
    // applies a discount and updates the final total
    public void applyDiscountSnapshot(String name, double amount){
        ensureEditable();
        if(name == null || name.isBlank() || name.contains(",") || !Double.isFinite(amount)){
            throw new InvalidInputException("Invalid discount");
        }
        discountName = name.trim();
        discountAmount = Math.round(Math.min(calculateSubtotal(), Math.max(0, amount)) * 100.0) / 100.0;
        finalTotal = Math.round((calculateSubtotal() - discountAmount) * 100.0) / 100.0;
    }
    // calc the final total after discount
    public double calculateFinalTotal(){
        return Math.round(Math.max(0, calculateSubtotal() - discountAmount) * 100.0) / 100.0;
    }
    // confirm payment and moves the order to the queue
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
    // mark the order as paid
    public void markPaid(String paymentSummary){
        confirmPayment(paymentSummary);
    }
    // change the order status if the transition is allowed
    public void transitionStatus(OrderStatus next){
        if(!paid || !status.canTransitionTo(next)){
            throw new InvalidOrderStateException("Cannot change order status from " + status + " to " + next + ".");
        }
        status = next;
    }
    public int getOrderId(){
     return orderNumberNumber(orderNumber); 
    }
    public double getTotal(){ 
     return calculateFinalTotal(); 
    }
    public void setStatus(OrderStatus status){ 
     transitionStatus(status); 
    }
    public void markAsPaid(){
      markPaid("Paid");
    }
    // find item using its product ID
    private OrderItem findItem(String productId){
        if(productId == null){ return null; 
        }
        for(OrderItem item : items){
            if(item.getProductId().equalsIgnoreCase(productId.trim())){ return item;
            }
        }
        return null;
    }
   // get item or throws an error if it doesn't exist
    private OrderItem requireItem(String productId){
        OrderItem item = findItem(productId);
        if(item == null){ throw new InvalidInputException("Order item not found."); }
        return item;
    }
    // make sure the order can still be edited
    private void ensureEditable(){
        if(paid || status != OrderStatus.NEW){
            throw new InvalidOrderStateException("A paid or queued order cannot be changed.");
        }
    }
}
