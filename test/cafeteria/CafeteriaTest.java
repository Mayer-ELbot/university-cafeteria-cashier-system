package cafeteria;

import cafeteria.data.DataManager;
import cafeteria.exception.InvalidInputException;
import cafeteria.exception.InvalidOrderStateException;
import cafeteria.model.Admin;
import cafeteria.model.CashPayment;
import cafeteria.model.Cashier;
import cafeteria.model.FixedDiscount;
import cafeteria.model.Order;
import cafeteria.model.OrderStatus;
import cafeteria.model.PercentageDiscount;
import cafeteria.model.Product;
import cafeteria.service.MenuService;
import cafeteria.service.QueueService;
import cafeteria.service.ReportService;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class CafeteriaTest {
    private Product coffee(){ return new Product("CF-01", "Latte", "Coffee", 25.00); }
    private Cashier cashier(){ return new Cashier("U-2", "cashier", "cashier123", "Demo cashier"); }
    private Admin admin(){ return new Admin("U-1", "admin", "admin123", "Demo admin"); }
    private Order paidOrder(QueueService queue, Product product){
        Order order = new Order(cashier());
        order.addItem(product, 2);
        order.applyDiscountSnapshot("None", 0);
        assertNotNull(queue.checkout(order, new cafeteria.model.NoDiscount(), new CashPayment(order.getOrderNumber(), 50, 50)));
        return order;
    }
    @Test
    void shouldValidateProductAndMenu(){
        MenuService menu = new MenuService();
        menu.addProduct(coffee());
        assertEquals("Latte", menu.getProductById(" cf-01 ").getName());
        assertThrows(InvalidInputException.class, () -> menu.addProduct(coffee()));
        assertThrows(InvalidInputException.class, () -> new Product("X", "Bad", "Coffee", -5));
    }
    @Test
    void shouldCalculateOrderAndDiscount(){
        Order order = new Order(cashier());
        order.addItem(coffee(), 2);
        assertEquals(50.0, order.calculateSubtotal(), 0.001);
        assertEquals(5.0, new PercentageDiscount("Student", 10).calculateDiscount(50), 0.001);
        order.applyDiscountSnapshot("Student", 5);
        assertEquals(45.0, order.calculateFinalTotal(), 0.001);
        assertEquals(15.0, new FixedDiscount("Offer", 15).calculateDiscount(50), 0.001);
    }
    @Test
    void shouldRejectInvalidOrderQuantity(){
        Order order = new Order(cashier());
        assertThrows(InvalidInputException.class, () -> order.addItem(coffee(), 0));
    }
    @Test
    void shouldRejectInsufficientCashAndAllowRetry(){
        Order order = new Order(cashier());
        order.addItem(coffee(), 2);
        order.applyDiscountSnapshot("Student", 5);
        QueueService queue = new QueueService();
        assertNull(queue.checkout(order, new PercentageDiscount("Student", 10), new CashPayment(order.getOrderNumber(), 45, 40)));
        assertFalse(order.isPaid());
        assertNotNull(queue.checkout(order, new PercentageDiscount("Student", 10), new CashPayment(order.getOrderNumber(), 45, 50)));
        assertTrue(order.isPaid());
        assertEquals(OrderStatus.QUEUED, order.getStatus());
    }
    @Test
    void shouldCalculateCashChange(){
        CashPayment payment = new CashPayment("ORD-9", 45, 50);
        assertTrue(payment.process());
        assertEquals(5.0, payment.getChangeDue(), 0.001);
    }
    @Test
    void shouldProcessQueueFifoAndRejectStatusJump(){
        QueueService queue = new QueueService();
        Product product = coffee();
        Order a = paidOrder(queue, product);
        Order b = paidOrder(queue, product);
        assertSame(a, queue.peekNext());
        assertSame(a, queue.startNextPreparation());
        assertSame(b, queue.startNextPreparation());
        Order d = new Order(cashier());
        assertThrows(InvalidOrderStateException.class, () -> d.transitionStatus(OrderStatus.READY));
        assertThrows(InvalidOrderStateException.class, () -> OrderStatus.NEW.nextActiveStatus());
    }
    @Test
    void shouldExcludeUnpaidOrdersFromSalesReport(){
        Product product = coffee();
        Order paid = paidOrder(new QueueService(), product);
        Order unpaid = new Order(cashier());
        unpaid.addItem(product, 1);
        ReportService reportService = new ReportService();
        List<Order> orders = List.of(paid, unpaid);
        assertTrue(reportService.buildReportSummary(admin(), orders).contains("Paid orders: 1"));
        assertThrows(InvalidInputException.class, () -> reportService.buildReportSummary(cashier(), orders));
    }
    @Test
    void shouldPersistAndReloadData(@TempDir Path tempDir){
        DataManager dataManager = new DataManager(tempDir.toString());
        List<Product> products = List.of(coffee(), new Product("P-002", "Fries", "Sandwiches", 20.00, false));
        dataManager.saveProducts(products);
        List<Product> reloadedProducts = dataManager.loadProducts();
        assertEquals(2, reloadedProducts.size());
        for(int i = 0; i < products.size(); i++){
            assertEquals(products.get(i).getProductId(), reloadedProducts.get(i).getProductId());
            assertEquals(products.get(i).getPrice(), reloadedProducts.get(i).getPrice(), 0.001);
            assertEquals(products.get(i).getName(), reloadedProducts.get(i).getName());
            assertEquals(products.get(i).isAvailable(), reloadedProducts.get(i).isAvailable());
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
    }
}
