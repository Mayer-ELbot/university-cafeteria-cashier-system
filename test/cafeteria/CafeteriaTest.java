/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package cafeteria;

import cafeteria.data.DataManager;
import cafeteria.exception.InvalidInputException;
import cafeteria.exception.InvalidOrderStateException;
import cafeteria.model.Admin;
import cafeteria.model.CardPayment;
import cafeteria.model.CashPayment;
import cafeteria.model.Cashier;
import cafeteria.model.FixedDiscount;
import cafeteria.model.Order;
import cafeteria.model.OrderStatus;
import cafeteria.model.Product;
import cafeteria.model.Receipt;
import cafeteria.model.User;
import cafeteria.service.MenuService;
import cafeteria.service.QueueService;
import cafeteria.service.ReportService;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *
 * @author elmohandes
 */
  
class CafeteriaTest {
    private User admin() {
        return new Admin("U-1", "admin", "admin123", "Admin");
    }

    private User cashier() {
        return new Cashier("U-2", "cashier", "cashier123", "Cashier");
    }

    private Product coffee() {
        return new Product("P-001", "Coffee", "Hot Drinks", 2.50);
    }

    private Order paidOrder(QueueService queueService, Product product) {
        Order order = new Order(cashier());
        order.addItem(product);
        Receipt receipt = queueService.checkout(order, null,
                new CashPayment(order.getOrderNumber(), order.calculateSubtotal(), 100.0));
        assertNotNull(receipt);
        return order;
    }

    @Test
    void shouldRejectInvalidProductPriceAndDuplicateId() {
        for (double price : new double[]{0, -5, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(InvalidInputException.class,
                    () -> new Product("P-001", "Coffee", "Hot Drinks", price));
        }
        assertThrows(InvalidInputException.class,
                () -> new Product("P-002", "Coffee, Milk", "Hot Drinks", 2.50));
        assertThrows(InvalidInputException.class,
                () -> new Product("P-002", "Coffee", "Hot, Drinks", 2.50));

        MenuService menuService = new MenuService();
        Product product = coffee();
        menuService.addProduct(admin(), product);
        assertThrows(InvalidInputException.class,
                () -> menuService.addProduct(admin(), new Product("p-001", "Tea", "Hot Drinks", 2)));
        assertThrows(InvalidInputException.class,
                () -> menuService.addProduct(cashier(), new Product("P-002", "Tea", "Hot Drinks", 2)));
        assertThrows(InvalidInputException.class, () -> product.updatePrice(-5));
        assertEquals(2.50, product.getPrice(), 0.001);
        assertEquals(1, menuService.getAllProducts().size());
    }

    @Test
    void shouldKeepOriginalPriceInOrderItemSnapshot() {
        Product product = coffee();
        Order order = new Order(cashier());
        order.addItem(product);
        product.updatePrice(9.00);

        assertEquals(2.50, order.getItems().get(0).getUnitPrice(), 0.001);
        assertEquals(2.50, order.calculateSubtotal(), 0.001);
    }

    @Test
    void shouldMergeDuplicateProductsAndLockPaidOrder() {
        Product product = coffee();
        Order order = new Order(cashier());
        order.addItem(product);
        order.addItem(product, 2);
        order.confirmPayment("test");

        assertEquals(1, order.getItems().size());
        assertEquals(3, order.getItems().get(0).getQuantity());
        assertThrows(InvalidOrderStateException.class, () -> order.addItem(product));
        assertThrows(InvalidOrderStateException.class, () ->
                order.updateQuantity(product.getProductId(), 4));
        assertThrows(InvalidOrderStateException.class, () ->
                order.removeItem(product.getProductId()));
    }

    @Test
    void shouldClampFixedDiscountSoTotalNeverNegative() {
        Order order = new Order(cashier());
        order.addItem(new Product("P-030", "Sandwich", "Food", 30.00));
        FixedDiscount discount = new FixedDiscount("Big", 50.00);

        double amount = discount.calculateDiscount(order.calculateSubtotal());
        assertEquals(30.00, amount, 0.001);
        order.applyDiscountSnapshot(discount.getName(), amount);
        assertEquals(0.00, order.calculateFinalTotal(), 0.001);
    }

    @Test
    void shouldKeepOrderUnpaidAndOutOfQueueOnFailedPayment() {
        QueueService queueService = new QueueService();
        Order order = new Order(cashier());
        order.addItem(coffee());
        double due = order.calculateSubtotal();

        assertNull(queueService.checkout(order, null, new
                CardPayment(order.getOrderNumber(), due, "Demo", "1234", false)));
        assertFalse(order.isPaid());
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertTrue(queueService.getActiveOrders().isEmpty());
        assertNull(queueService.peekNext());

        assertNull(queueService.checkout(order, null, new
                CashPayment(order.getOrderNumber(), due, 1.00)));
        assertFalse(order.isPaid());
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertTrue(queueService.getActiveOrders().isEmpty());
        assertNull(queueService.peekNext());

        assertNotNull(queueService.checkout(order, null, new
                CashPayment(order.getOrderNumber(), due, 10.00)));
        assertTrue(order.isPaid());
        assertSame(order, queueService.peekNext());
    }

    @Test
    void shouldProcessQueueFifoAndRejectStatusJump() {
        QueueService queueService = new QueueService();
        Product product = coffee();
        Order a = paidOrder(queueService, product);
        Order b = paidOrder(queueService, product);
        Order c = paidOrder(queueService, product);

        assertSame(a, queueService.peekNext());
        assertSame(a, queueService.startNextPreparation());
        assertSame(b, queueService.startNextPreparation());
        assertSame(c, queueService.peekNext());

        Order d = new Order(cashier());
        assertThrows(InvalidOrderStateException.class, () ->
                d.transitionStatus(OrderStatus.READY));
        assertThrows(InvalidOrderStateException.class,
                OrderStatus.NEW::nextActiveStatus);
    }

    @Test
    void shouldExcludeUnpaidOrdersFromSalesReport() {
        Product product = coffee();
        Order paid = paidOrder(new QueueService(), product);
        Order unpaid = new Order(cashier());
        unpaid.addItem(product);
        ReportService reportService = new ReportService();
        List<Order> orders = List.of(paid, unpaid);

        assertTrue(reportService.buildReportSummary(admin(), orders).contains("Paid orders: 1"));
        assertThrows(InvalidInputException.class, () ->
                reportService.buildReportSummary(cashier(), orders));
    }

    @Test
    void shouldPersistAndReloadData(@TempDir Path tempDir) {
        DataManager dataManager = new DataManager(tempDir.toString());
        List<Product> products = List.of(coffee(), new Product("P-002", "Fries",
                "Sandwiches", 20.00, false));
        dataManager.saveProducts(products);
        List<Product> reloadedProducts = dataManager.loadProducts();
        assertEquals(2, reloadedProducts.size());
        for (int i = 0; i < products.size(); i++) {
            assertEquals(products.get(i).getProductId(),
                    reloadedProducts.get(i).getProductId());
            assertEquals(products.get(i).getPrice(), reloadedProducts.get(i).getPrice(), 0.001);
            assertEquals(products.get(i).getName(), reloadedProducts.get(i).getName());
            assertEquals(products.get(i).isAvailable(),
                    reloadedProducts.get(i).isAvailable());
        }

        Order paid = paidOrder(new QueueService(), products.get(0));
        dataManager.saveOrders(List.of(paid));
        List<Order> reloadedOrders = dataManager.loadOrders();
        assertEquals(1, reloadedOrders.size());
        Order reloaded = reloadedOrders.get(0);
        assertEquals(paid.getOrderNumber(), reloaded.getOrderNumber());
        assertTrue(reloaded.isPaid());
        assertEquals(OrderStatus.QUEUED, reloaded.getStatus());
        assertEquals(paid.getFinalTotal(), reloaded.getFinalTotal(), 0.001);
        assertTrue(orderNumber(new Order(cashier())) > orderNumber(reloaded));
    }

    private int orderNumber(Order order) {
        return Integer.parseInt(order.getOrderNumber().substring("ORD-".length()));
    }
}