package cafeteria.data;

import cafeteria.exception.CafeteriaException;
import cafeteria.model.Order;
import cafeteria.model.OrderItem;
import cafeteria.model.OrderStatus;
import cafeteria.model.Product;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataManager {
    private final String folderPath;
    public DataManager(){ this("data"); }
    public DataManager(String folderPath){ this.folderPath = folderPath == null || folderPath.isBlank() ? "data" : folderPath; }

    public void saveProducts(List<Product> products){
        writeFile("products.csv", writer -> {
            writer.write("productId,name,category,price,available"); writer.newLine();
            if(products != null){
                for(Product p : products){
                    writer.write(csv(p.getProductId()) + "," + csv(p.getName()) + "," + csv(p.getCategory()) + "," + p.getPrice() + "," + p.isAvailable());
                    writer.newLine();
                }
            }
        });
    }
    public List<Product> loadProducts(){
        Path path = path("products.csv");
        if(!Files.exists(path)){
            Path sample = Path.of("sample-data", "products.csv");
            if(Files.exists(sample)){
                try { Files.createDirectories(path.getParent()); Files.copy(sample, path); }
                catch(IOException e){ throw new CafeteriaException("Could not copy the sample menu: " + e.getMessage()); }
            } else { return new ArrayList<>(); }
        }
        ArrayList<Product> result = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)){
            String line = reader.readLine();
            while((line = reader.readLine()) != null){
                String[] values = parseCsvLine(line, -1);
                if(values.length == 5){ result.add(new Product(values[0], values[1], values[2], Double.parseDouble(values[3]), Boolean.parseBoolean(values[4]))); }
            }
        } catch(Exception e){ throw new CafeteriaException("Could not load products: " + e.getMessage()); }
        return result;
    }
    public void saveOrders(List<Order> orders){
        writeFile("order-items.csv", writer -> {
            writer.write("orderNumber,productId,productName,unitPrice,quantity"); writer.newLine();
            if(orders != null){
                for(Order o : orders){
                    if(o.isPaid()){
                        for(OrderItem item : o.getItems()){
                            writer.write(csv(o.getOrderNumber()) + "," + csv(item.getProductId()) + "," + csv(item.getProductName()) + "," + item.getUnitPrice() + "," + item.getQuantity());
                            writer.newLine();
                        }
                    }
                }
            }
        });
        writeFile("orders.csv", writer -> {
            writer.write("orderNumber,cashierUsername,orderDate,status,paid,discountName,discountAmount,finalTotal,paymentSummary"); writer.newLine();
            if(orders != null){
                for(Order o : orders){
                    if(o.isPaid()){
                        writer.write(csv(o.getOrderNumber()) + "," + csv(o.getCashierUsername()) + "," + csv(o.getOrderDate()) + "," + o.getStatus() + "," + o.isPaid() + "," + csv(o.getDiscountName()) + "," + o.getDiscountAmount() + "," + o.getFinalTotal() + "," + csv(o.getPaymentSummary()));
                        writer.newLine();
                    }
                }
            }
        });
    }
    public List<Order> loadOrders(){
        ArrayList<Order> result = new ArrayList<>();
        Path ordersPath = path("orders.csv");
        if(!Files.exists(ordersPath)){ return result; }
        Map<String, List<OrderItem>> items = new HashMap<>();
        Path itemsPath = path("order-items.csv");
        if (Files.notExists(itemsPath)) {
            itemsPath = path("order_items.csv");
        }
        if (Files.exists(itemsPath)) {
            try (BufferedReader reader = Files.newBufferedReader(itemsPath, StandardCharsets.UTF_8)) {
                reader.readLine();
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] values = parseCsvLine(line, -1);
                    if (values.length == 5) {
                        OrderItem item = new OrderItem(values[1], values[2],
                                Double.parseDouble(values[3]), Integer.parseInt(values[4]));
                        items.computeIfAbsent(values[0], key -> new ArrayList<>()).add(item);
                    }
                }
            } catch (IOException e) {
                throw new CafeteriaException("Could not load order items: " + e.getMessage());
            }
        }
        try (BufferedReader reader = Files.newBufferedReader(ordersPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return result;
            }
            int columns = header.split(",", -1).length;
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = parseCsvLine(line, columns);
                if (values.length != 7 && values.length != 9) {
                    continue;
                }
                boolean hasDiscountColumns = values.length == 9;
                String discountName = hasDiscountColumns ? values[5] : "None";
                double discountAmount = hasDiscountColumns ? Double.parseDouble(values[6]) : 0.0;
                double total = Double.parseDouble(values[values.length - 2]);
                String paymentSummary = values[values.length - 1];
                result.add(new Order(values[0], values[1], values[2],
                        OrderStatus.valueOf(values[3]), Boolean.parseBoolean(values[4]),
                        discountName, discountAmount, total, paymentSummary, items.get(values[0])));
            }
        } catch (Exception e) {
            throw new CafeteriaException("Could not load orders: " + e.getMessage());
        }
        return result;
    }
    private Path path(String file){ return Path.of(folderPath, file); }
    private interface WriterAction { void write(BufferedWriter writer) throws IOException; }
    private void writeFile(String file, WriterAction action) {
        Path target = path(file);
        try {
            Files.createDirectories(target.getParent());
            Path temp = Files.createTempFile(target.getParent(), file, ".tmp");
            try {
                try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                    action.write(writer);
                }
                try {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            throw new CafeteriaException("Could not save " + file + ": " + e.getMessage());
        }
    }

    private static String csv(String raw) {
        if (raw == null) {
            return "";
        }
        boolean needsQuotes = raw.contains(",") || raw.contains("\"")
                || raw.contains("\n") || raw.contains("\r");
        if (!needsQuotes) {
            return raw;
        }
        String escaped = raw.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private static String[] parseCsvLine(String line, int limit) {
        if (!line.contains("\"")) {
            return line.split(",", limit);
        }

        // Commas inside quotes are part of the value.
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            boolean moreColumns = limit < 0 || fields.size() < limit - 1;
            if (c == '"' && inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                current.append('"');
                i++;
            } else if (c == '"' && (inQuotes || current.length() == 0)) {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes && moreColumns) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
