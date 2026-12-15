package cafeteria.service;

import cafeteria.model.Product;
import cafeteria.model.User;
import cafeteria.exception.InvalidInputException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MenuService {
    private final ArrayList<Product> products;

    public MenuService(){
        products = new ArrayList<>();
    }
    public void addProduct(Product product){
        if(product == null){
            throw new InvalidInputException("Product is required.");
        }
        if(findById(product.getProductId()) != null){
            throw new InvalidInputException("Product ID already exists.");
        }
        products.add(product);
    }
    public void addProduct(User actor, Product product){
        checkAdmin(actor);
        addProduct(product);
    }
    public void updatePrice(User actor, String productId, double price){
        checkAdmin(actor);
        Product product = getProductById(productId);
        product.updatePrice(price);
    }
    public void activateProduct(User actor, String productId){
        checkAdmin(actor);
        getProductById(productId).activate();
    }
    public void removeProduct(String productId){
        Product product = findById(productId);
        if(product == null){
            throw new InvalidInputException("Product not found.");
        }
        product.deactivate();
    }
    public void removeProduct(User actor, String productId){
        checkAdmin(actor);
        removeProduct(productId);
    }
    public Product findById(String productId){
        if(productId == null){
            return null;
        }
        for(Product product : products){
            if(product.getProductId().equalsIgnoreCase(productId.trim())){
                return product;
            }
        }
        return null;
    }
    public Product getProductById(String productId){
        Product product = findById(productId);
        if(product == null){
            throw new InvalidInputException("Product not found.");
        }
        return product;
    }
    public ArrayList<Product> getAvailableProducts(){
        ArrayList<Product> result = new ArrayList<>();
        for(Product product : products){
            if(product.isAvailable()){
                result.add(product);
            }
        }
        return result;
    }
    public ArrayList<Product> getAllProducts(){
        return new ArrayList<>(products);
    }
    public Set<String> getCategories(){
        Set<String> categories = new HashSet<>();
        for(Product product : products){
            categories.add(product.getCategory());
        }
        return categories;
    }
    public void replaceProducts(java.util.List<Product> loadedProducts){
        products.clear();
        if(loadedProducts != null){
            for(Product product : loadedProducts){
                addProduct(product);
            }
        }
    }
    private void checkAdmin(User actor){
        if(actor == null || !actor.isActive() || !actor.canManageMenu()){
            throw new InvalidInputException("Only an active admin can manage the menu.");
        }
    }
}
