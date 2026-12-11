/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.service;

import cafeteria.model.Product;
import cafeteria.exception.InvalidInputException;
import java.util.ArrayList;

/**
 *
 * @author PC
 */
public class MenuService {
     private ArrayList<Product> products;

    public MenuService() {
        products = new ArrayList<>();
    }
    public void addProduct(Product product) throws InvalidInputException {

    if (product == null) {
        throw new InvalidInputException("Product cannot be null");
    }

    for (Product p : products) {
        if (p.getId() == product.getId()) {
            throw new InvalidInputException("Product ID already exists");
        }
    }

    if (product.getPrice() <= 0) {
        throw new InvalidInputException("Price must be greater than zero");
    }

    products.add(product);
}
    public void removeProduct(int productId) throws InvalidInputException {

    for (Product p : products) {

        if (p.getId() == productId) {
            products.remove(p);
            return;
        }
    }

    throw new InvalidInputException("Product not found");
}
    public Product getProductById(int productId)
        throws InvalidInputException {

    for (Product p : products) {

        if (p.getId() == productId) {
            return p;
        }
    }

    throw new InvalidInputException("Product not found");
}
    public ArrayList<Product> getAllProducts() {
    return new ArrayList<>(products);
}
}
