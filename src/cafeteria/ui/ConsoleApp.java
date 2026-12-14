package cafeteria.ui;

import cafeteria.data.DataManager;
import cafeteria.exception.CafeteriaException;
import cafeteria.model.Admin;
import cafeteria.model.CardPayment;
import cafeteria.model.CashPayment;
import cafeteria.model.Cashier;
import cafeteria.model.Discount;
import cafeteria.model.FixedDiscount;
import cafeteria.model.NoDiscount;
import cafeteria.model.Order;
import cafeteria.model.OrderItem;
import cafeteria.model.Payment;
import cafeteria.model.PercentageDiscount;
import cafeteria.model.Product;
import cafeteria.model.Receipt;
import cafeteria.model.User;
import cafeteria.service.AuthService;
import cafeteria.service.MenuService;
import cafeteria.service.QueueService;
import cafeteria.service.ReportService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConsoleApp {
    private final InputHelper input = new InputHelper();
    private final AuthService auth = new AuthService();
    private final MenuService menu = new MenuService();
    private final QueueService queue = new QueueService();
    private final ReportService reports = new ReportService();
    private final DataManager data = new DataManager();
    private final ArrayList<Order> history = new ArrayList<>();

    public void start(){
        menu.replaceProducts(data.loadProducts());
        history.addAll(data.loadOrders());
        queue.restoreActiveFromHistory(history);
        System.out.println("=== RESTO CAFE ===");
        while(true){
            User user = login();
            if(user == null){ break; }
            if(user instanceof Admin){ adminMenu(user); }
            else if(user instanceof Cashier){ cashierMenu(user); }
            auth.logout();
        }
        System.out.println("Goodbye.");
    }
    private User login(){
        while(true){
            System.out.println("\n1) Login    0) Exit");
            int choice = input.readIntInRange("Choice: ", 0, 1);
            if(choice == 0){ return null; }
            String username = input.readNonEmptyString("Username: ");
            String password = input.readNonEmptyString("Password: ");
            User user = auth.login(username, password);
            if(user != null){
                System.out.println("Welcome " + user.getFullName() + " (" + user.getRoleName() + ")");
                return user;
            }
            System.out.println("Invalid username or password.");
        }
    }
    private void adminMenu(User admin){
        boolean loggedIn = true;
        while(loggedIn){
            System.out.println("\nADMIN MENU\n1) Add product       2) Change price   3) Deactivate    4) Activate");
            System.out.println("5) View queue      6) Update queue   7) Sales report     0) Logout");
            int choice = input.readIntInRange("Choose: ", 0, 7);
            try{
                switch(choice){
                    case 1: addProduct(admin); break;
                    case 2: changePrice(admin); break;
                    case 3: disableProduct(admin); break;
                    case 4: activateProduct(admin); break;
                    case 5: printQueue(); break;
                    case 6: updateQueue(); break;
                    case 7: System.out.println(reports.buildReportSummary(admin, history)); break;
                    case 0: loggedIn = false; break;
                }
            } catch(CafeteriaException e){ System.out.println("Error: " + e.getMessage()); }
        }
    }
    private void cashierMenu(User cashier){
        boolean loggedIn = true;
        while(loggedIn){
            System.out.println("\nCASHIER MENU\n1) View menu      2) New order   3) View queue   4) Update queue   0) Logout");
            int choice = input.readIntInRange("Choose: ", 0, 4);
            try{
                switch(choice){
                    case 1:
                        printProducts(menu.getAvailableProducts());
                        System.out.println("Categories: " + menu.getCategories());
                        break;
                    case 2: createOrder(cashier); break;
                    case 3: printQueue(); break;
                    case 4: updateQueue(); break;
                    case 0: loggedIn = false; break;
                }
            } catch(CafeteriaException e){ System.out.println("Error: " + e.getMessage()); }
        }
    }
    private void addProduct(User admin){
        String id = input.readNonEmptyString("Product ID: ");
        String name = input.readNonEmptyString("Name: ");
        String category = chooseCategory();
        double price = input.readPositiveDouble("Price: ");
        menu.addProduct(admin, new Product(id, name, category, price));
        saveAll();
        System.out.println("Product added.");
    }
    private String chooseCategory(){
        ArrayList<String> categories = new ArrayList<>(menu.getCategories());
        categories.sort(String.CASE_INSENSITIVE_ORDER);
        System.out.println("Available categories:");
        for(int i = 0; i < categories.size(); i++){
            System.out.println((i + 1) + ") " + categories.get(i));
        }
        int addNewChoice = categories.size() + 1;
        System.out.println(addNewChoice + ") Add a new category");
        int choice = input.readIntInRange("Choose category: ", 1, addNewChoice);
        if(choice == addNewChoice){ return input.readNonEmptyString("New category name: "); }
        return categories.get(choice - 1);
    }
    private void changePrice(User admin){
        String id = input.readNonEmptyString("Product ID: ");
        double price = input.readPositiveDouble("New price (EGP): ");
        menu.updatePrice(admin, id, price);
        saveAll();
        System.out.println("Price updated.");
    }
    private void activateProduct(User admin){
        String id = input.readNonEmptyString("Product ID: ");
        menu.activateProduct(admin, id);
        saveAll();
        System.out.println("Product activated.");
    }
    private void disableProduct(User admin){
        String id = input.readNonEmptyString("Product ID: ");
        menu.removeProduct(admin, id);
        saveAll();
        System.out.println("Product disabled.");
    }
    private void createOrder(User cashier){
        Order order = new Order(cashier);
        printProducts(menu.getAvailableProducts());
        while(true){
            String id = input.readNonEmptyString("Product ID, LIST to view menu, or DONE: ");
            if(id.equalsIgnoreCase("DONE")){ break; }
            if(id.equalsIgnoreCase("LIST")){ printProducts(menu.getAvailableProducts()); continue; }
            Product product = menu.findById(id);
            if(product == null || !product.isAvailable()){
                System.out.println("Product is unavailable.");
                continue;
            }
            try{
                int quantity = input.readIntInRange("Quantity: ", 1, 100);
                order.addItem(product, quantity);
                System.out.println("Item added.");
            } catch(CafeteriaException e){ System.out.println("Error: " + e.getMessage()); }
        }
        if(order.isEmpty()){
            System.out.println("Empty order cancelled.");
            return;
        }
        for(OrderItem item : order.getItems()){
            System.out.printf(Locale.US, "%s x%d = EGP %.2f%n", item.getProductName(), item.getQuantity(), item.getLineTotal());
        }
        double subtotal = order.calculateSubtotal();
        System.out.printf(Locale.US, "Subtotal: EGP %.2f%n", subtotal);
        Discount discount = readDiscount();
        double discountAmount = discount.calculateDiscount(subtotal);
        order.applyDiscountSnapshot(discount.getName(), discountAmount);
        double due = order.calculateFinalTotal();
        System.out.printf(Locale.US, "Due: EGP %.2f%n", due);
        while(true){
            int choice = input.readIntInRange("1) Cash         2) Demo card: ", 1, 2);
            Payment payment = readPayment(order, due, choice);
            Receipt receipt = queue.checkout(order, discount, payment);
            if(receipt != null){
                history.add(order);
                saveAll();
                System.out.println(receipt.formatReceipt());
                return;
            }
            System.out.println("Payment failed: " + payment.getMessage());
            if(input.readIntInRange("1) Retry payment         2) Cancel order: ", 1, 2) == 2){
                System.out.println("Order cancelled.");
                return;
            }
        }
    }
    private Discount readDiscount(){
        while(true){
            int choice = input.readIntInRange("1) No discount         2) Percentage   3) Fixed: ", 1, 3);
            try{
                if(choice == 1){ return new NoDiscount(); }
                String name = input.readNonEmptyString("Discount name: ");
                if(choice == 2){
                    double percentage = input.readPositiveDouble("Percentage: ");
                    return new PercentageDiscount(name, percentage);
                }
                double amount = input.readPositiveDouble("Discount amount: ");
                return new FixedDiscount(name, amount);
            } catch(CafeteriaException e){ System.out.println("Error: " + e.getMessage()); }
        }
    }
    private Payment readPayment(Order order, double due, int choice){
        String orderNumber = order.getOrderNumber();
        if(choice == 1){
            double cash = input.readNonNegativeDouble("Cash received (EGP): ");
            return new CashPayment(orderNumber, due, cash);
        }
        String cardHolder = input.readNonEmptyString("Demo card holder: ");
        String lastFourDigits = input.readFourDigits("Demo last four digits: ");
        boolean approved = input.readIntInRange("Simulate approval? 1) Yes      0) No: ", 0, 1) == 1;
        return new CardPayment(orderNumber, due, cardHolder, lastFourDigits, approved);
    }
    private void printQueue(){
        List<Order> active = queue.getActiveOrders();
        if(active.isEmpty()){ System.out.println("Queue is empty."); return; }
        for(Order order : active){
            System.out.printf("%s | %s | %d min (estimate)%n", order.getDisplayOrderNumber(), order.getStatus(), queue.estimateWaitMinutes(order));
        }
    }
    private void updateQueue(){
        while(true){
            printQueue();
            System.out.println("1) Start next waiting order");
            System.out.println("2) Mark an order READY");
            System.out.println("3) Complete a READY order");
            System.out.println("0) Back");
            int choice = input.readIntInRange("Choose: ", 0, 3);
            if(choice == 0){ return; }
            try{
                if(choice == 1){
                    Order started = queue.startNextPreparation();
                    if(started == null){ System.out.println("No orders waiting."); }
                    else { System.out.println(started.getDisplayOrderNumber() + " is now PREPARING."); }
                } else {
                    String orderNumber = input.readNonEmptyString("Order number (example: Order 1): ");
                    if(choice == 2){
                        queue.markOrderReady(orderNumber);
                        System.out.println(orderNumber + " is now READY.");
                    } else {
                        queue.completeOrder(orderNumber);
                        System.out.println(orderNumber + " is COMPLETED.");
                    }
                }
                saveAll();
            } catch(CafeteriaException e){ System.out.println("Error: " + e.getMessage()); }
        }
    }
    private void saveAll(){
        data.saveProducts(menu.getAllProducts());
        data.saveOrders(history);
    }
    private void printProducts(List<Product> products){
        if(products.isEmpty()){ System.out.println("No products found."); return; }
        for(Product product : products){ System.out.println(product); }
    }
}
