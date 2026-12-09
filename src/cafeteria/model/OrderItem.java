/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author Rokai
 */
public class OrderItem {
    private Product product;
private int quantity;


public OrderItem( Product product , int quantity){
    this.product=product;
    this.quantity=quantity;
    
}
public int getQuantity(){
    return quantity;
}
public double getSubtotal(){
    return quantity*product.getPrice();
}
public Product getProduct(){
    return product;
}
}