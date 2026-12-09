
import cafeteria.exception.InvalidInputException;
import cafeteria.model.Product;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author PC
 */
public class OrderItem {
    private Product product;
    private int quantity;
    private double unitPrice;
    
    public OrderItem(Product product, int quantity)
        throws InvalidInputException {

    if (product == null) {
        throw new InvalidInputException("Product cannot be null");
    }

    if (quantity <= 0) {
        throw new InvalidInputException("Quantity must be greater than zero");
    }

    this.product = product;
    this.quantity = quantity;
    this.unitPrice = product.getPrice();
}
    public Product getProduct() {
    return product;
}

public int getQuantity() {
    return quantity;
}

public double getUnitPrice() {
    return unitPrice;
}
//calc. price
public double getSubtotal() {
    return quantity * unitPrice;
}
// helps us when printing order details
@Override
public String toString() {
    return product.getName()
            + " x " + quantity
            + " = " + getSubtotal() + " EGP";
}

}

