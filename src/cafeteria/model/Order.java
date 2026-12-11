/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;
import cafeteria.exception.InvalidOrderStateException;
import java.util.ArrayList;

/**
 *
 * @author Rokai
 */
public class Order {
    private final int orderId;
    private ArrayList<OrderItem>items;
    private OrderStatus status;
    private double total;
    private boolean paid = false;
    
    public Order(int orderId){
       this.orderId=orderId;
      this.items = new ArrayList<>();
        status=OrderStatus.PENDING;
       total=0;
    }
    // every time item is added , the total price is updated immediately
    public void addItem(OrderItem orderItem) {
    this.items.add(orderItem);
    calculateTotal();
}
   public void calculateTotal() {
    total = 0;

    for (OrderItem item : items) {
        total += item.getSubtotal();
    }
}
public int getOrderId(){
    return orderId;
}
public ArrayList<OrderItem> getItems() {
    return new ArrayList<>(items);
}
public double getTotal(){
    return total;
}
public OrderStatus getStatus(){
    return status;
}
public void setStatus(OrderStatus status) {
    this.status = status;
}
//signs in paid status
public void markAsPaid() {
    this.paid = true;
}
// to know paid status
public boolean isPaid() {
    return paid;
}
//order cancelation
public void cancelOrder() throws InvalidOrderStateException {
    if (paid) {
        throw new InvalidOrderStateException(
            "Cannot cancel an order that has been paid!"
        );
    }

    this.status = OrderStatus.CANCELLED;
}
}

