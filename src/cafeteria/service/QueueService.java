/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.service;

import cafeteria.exception.InvalidInputException;
import cafeteria.exception.InvalidOrderStateException;
import cafeteria.model.Discount;
import cafeteria.model.NoDiscount;
import cafeteria.model.Order;
import cafeteria.model.OrderStatus;
import cafeteria.model.Payment;
import cafeteria.model.Receipt;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class QueueService {
    private final Queue<Order> waitingQueue = new LinkedList<>();
    private final ArrayList<Order> activeOrders = new ArrayList<>();
    private final int averagePrepMinutes;

    public QueueService() {
        this(5);
    }

    public QueueService(int averagePrepMinutes) {
        if (averagePrepMinutes <= 0) {
            throw new InvalidInputException("Preparation time must be positive.");
        }
        this.averagePrepMinutes = averagePrepMinutes;
    }

    public Receipt checkout(Order order, Discount discount, Payment payment) {
        if (order == null || payment == null) {
            throw new InvalidInputException("Order and payment are required.");
        }
        if (order.isEmpty() || order.isPaid() || order.getStatus() != OrderStatus.NEW) {
            throw new InvalidOrderStateException("Only a new, non-empty order can be paid.");
        }
        if (!order.getOrderNumber().equals(payment.getOrderNumber())) {
            throw new InvalidInputException("Payment belongs to a different order.");
        }
        if (discount == null) {
            discount = new NoDiscount();
        }
        double subtotal = order.calculateSubtotal();
        double discountAmount = discount.calculateDiscount(subtotal);
        order.applyDiscountSnapshot(discount.getName(), discountAmount);

        double total = order.calculateFinalTotal();
        if (Math.abs(payment.getAmountDue() - total) >= 0.001) {
            throw new InvalidInputException("Payment does not match the order total.");
        }
        if (!payment.process()) {
            return null;
        }
        order.confirmPayment(payment.getSummary());
        enqueue(order);
        int waitMinutes = estimateWaitMinutes(order);
        return new Receipt(order, waitMinutes);
    }

    public void enqueue(Order order) {
        if (order == null || !order.isPaid() || order.getStatus() != OrderStatus.QUEUED) {
            throw new InvalidOrderStateException("Only paid, queued orders can enter the queue.");
        }
        for (Order active : activeOrders) {
            if (active.getOrderNumber().equals(order.getOrderNumber())) {
                throw new InvalidOrderStateException("This order is already queued.");
            }
        }
        waitingQueue.add(order);
        activeOrders.add(order);
    }

    public Order peekNext() {
        return waitingQueue.peek();
    }

    public Order startNextPreparation() {
        Order order = waitingQueue.poll();
        if (order != null) {
            order.transitionStatus(OrderStatus.PREPARING);
        }
        return order;
    }

    public void advanceOrderStatus(String orderNumber) {
        for (int i = 0; i < activeOrders.size(); i++) {
            Order order = activeOrders.get(i);
            if (order.getOrderNumber().equalsIgnoreCase(orderNumber)) {
                OrderStatus next = order.getStatus().nextActiveStatus();
                order.transitionStatus(next);
                if (next == OrderStatus.PREPARING) {
                    waitingQueue.remove(order);
                }
                if (next == OrderStatus.COMPLETED) {
                    activeOrders.remove(i);
                }
                return;
            }
        }
        throw new InvalidInputException("Active order not found.");
    }

    public List<Order> getActiveOrders() {
        return List.copyOf(activeOrders);
    }

    public int estimateWaitMinutes(Order order) {
        if (order == null) {
            throw new InvalidInputException("Order is required.");
        }
        if (order.getStatus() == OrderStatus.READY || order.getStatus() == OrderStatus.COMPLETED) {
            return 0;
        }
        if (order.getStatus() == OrderStatus.PREPARING) {
            return averagePrepMinutes;
        }
        int preparing = 0;
        for (Order active : activeOrders) {
            if (active.getStatus() == OrderStatus.PREPARING) {
                preparing++;
            }
        }
        int ahead = 0;
        for (Order waiting : waitingQueue) {
            if (waiting == order) {
                break;
            }
            ahead++;
        }
        return (preparing + ahead + 1) * averagePrepMinutes;
    }

    public void restoreActiveFromHistory(List<Order> history) {
        activeOrders.clear();
        waitingQueue.clear();
        if (history == null) {
            return;
        }
        for (Order order : history) {
            if (order == null || !order.isPaid()) {
                continue;
            }
            OrderStatus status = order.getStatus();
            if (status == OrderStatus.QUEUED) {
                enqueue(order);
            } else if (status == OrderStatus.PREPARING || status == OrderStatus.READY) {
                activeOrders.add(order);
            }
        }
    }
}
