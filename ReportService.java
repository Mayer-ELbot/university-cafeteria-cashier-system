package cafeteria.service;

import cafeteria.exception.InvalidInputException;
import cafeteria.model.Order;
import cafeteria.model.OrderItem;
import cafeteria.model.User;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportService {
    public String buildReportSummary(User actor, List<Order> allOrders){
        if(actor == null || !actor.isActive() || !actor.canManageMenu()){
            throw new InvalidInputException("Only an active admin can view reports.");
        }
        int paidCount = 0;
        double revenue = 0;
        Map<String, Integer> quantities = new HashMap<>();
        if(allOrders != null){
            for(Order order : allOrders){
                if(order != null && order.isPaid()){
                    paidCount++;
                    revenue += order.getFinalTotal();
                    for(OrderItem item : order.getItems()){
                        quantities.put(item.getProductName(), quantities.getOrDefault(item.getProductName(), 0) + item.getQuantity());
                    }
                }
            }
        }
        Map<String, Integer> sorted = new TreeMap<>(quantities);
        StringBuilder result = new StringBuilder();
        result.append("Sales report\n");
        result.append("Paid orders: ").append(paidCount).append("\n");
        result.append(String.format(Locale.US, "Total sales: EGP %.2f%n", revenue));
        result.append("Products sold:\n");
        for(Map.Entry<String, Integer> entry : sorted.entrySet()){
            result.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        return result.toString();
    }
    public int getTotalOrders(List<Order> orders){ return orders == null ? 0 : orders.size(); }
    public double getTotalSales(List<Order> orders){
        double total = 0;
        if(orders != null){ for(Order order : orders){ if(order != null && order.isPaid()){ total += order.getFinalTotal(); } } }
        return total;
    }
    public int getCompletedOrders(List<Order> orders){
        int count = 0;
        if(orders != null){ for(Order order : orders){ if(order != null && order.getStatus() == cafeteria.model.OrderStatus.COMPLETED){ count++; } } }
        return count;
    }
}
