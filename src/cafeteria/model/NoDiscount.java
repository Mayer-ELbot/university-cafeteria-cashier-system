/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author PC
 */
public class NoDiscount implements Discount{
    //there's no discount ,so the customer pays the original price
    @Override
    public double applyDiscount(double total){
        return total;
    }
}
