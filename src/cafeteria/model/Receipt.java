package cafeteria.model;

import java.util.Locale;

public class Receipt {
    private final Order order;
    private final int waitMinutes;
    public Receipt(Order order, int waitMinutes){
        if(order == null || !order.isPaid() || waitMinutes < 0){
            throw new IllegalArgumentException("A paid order and valid wait estimate are required.");
        }
        this.order = order;
        this.waitMinutes = waitMinutes;
    }
    public String formatReceipt(){
        StringBuilder result = new StringBuilder();
        result.append("---------- RESTO CAFE RECEIPT ----------\n");
        result.append("Order: ").append(order.getDisplayOrderNumber()).append("\n");
        result.append("Date: ").append(order.getOrderDate()).append("\n");
        for(OrderItem item : order.getItems()){
            result.append(String.format(Locale.US, "%s x%d  EGP %.2f%n", item.getProductName(), item.getQuantity(), item.getLineTotal()));
        }
        result.append(String.format(Locale.US, "Subtotal: EGP %.2f%n", order.calculateSubtotal()));
        result.append(String.format(Locale.US, "Discount (%s): EGP %.2f%n", order.getDiscountName(), order.getDiscountAmount()));
        result.append(String.format(Locale.US, "Total due: EGP %.2f%n", order.getFinalTotal()));
        result.append("Payment: ").append(order.getPaymentSummary()).append("\n");
        result.append("Estimated wait: ").append(waitMinutes).append(" minutes\n");
        result.append("----------------------------------------");
        return result.toString();
    }
    public int getEstimatedWaitMinutes(){ return waitMinutes; }
}
