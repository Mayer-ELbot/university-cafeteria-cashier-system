/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import cafeteria.model.Order;
import cafeteria.model.OrderStatus;
import java.util.ArrayList;

/**
 *
 * @author PC
 */
// Here we get the total number of orders
public class ReportService {
     public int getTotalOrders(ArrayList<Order> orders) {
        return orders.size();
    }
     //we add up the prices of all paid orders
     public double getTotalSales(ArrayList<Order> orders) {
    double sales = 0;

    for (Order order : orders) {
        if (order.isPaid()) {
            sales += order.getTotal();
        }
    }
    return sales;
     }
     // count all completed orders
     public int getCompletedOrders(ArrayList<Order> orders){
       int count=0;
       for (Order order : orders) {
       if (order.getStatus()== OrderStatus.COMPLETED){
           count++;}
}
       return count;
     }
     //count all cancelled orders
     public int getCancelledOrders(ArrayList<Order> orders){
         int count=0;
         for (Order order : orders) {
       if (order.getStatus()== OrderStatus.CANCELLED){
           count++;}
         }
         return count;
     }
         
}
     
     