/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author PC
 */
public class FixedDiscount implements Discount {
    private double amount;

    public FixedDiscount(double amount) {
        this.amount = amount;
    }
    //subtracts a fixed dis amount from the total
    @Override
    public double applyDiscount(double total){
        double finalTotal = total - amount;
        if(finalTotal>0){
            return 0;
        }
        return finalTotal;
    }
}
