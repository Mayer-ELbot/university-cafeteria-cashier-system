/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;
import java.util.ArrayList;
/**
 *
 * @author Rokai
 */
public class Order {
    private int orderId;
    private ArrayList<OrderItem>items;
    private OrderStatus status;
    private double total;
    public Order(int orderId){
       this.orderId=orderId;
      this.items = new ArrayList<>();;
        status=OrderStatus.PENDING;
       total=0;
    }
    public void addItem(OrderItem orderItem) {
this.items.add(orderItem);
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
public double getTotal(){
    return total;
}
public OrderStatus getStatus(){
    return status;
}
public void setStatus(OrderStatus status) {
    this.status = status;
}
} 
