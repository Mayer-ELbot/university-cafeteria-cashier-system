package cafeteria.model;

import cafeteria.exception.InvalidInputException;
import java.util.Locale;

public class Product {
  private final String productId;
  private String name;
  private String category;
  private double price;
  private boolean available;

  public Product(String productId, String name, String category, double price){
      this(productId, name, category, price, true);
  }
  public Product(String productId, String name, String category, double price, boolean available){
      this.productId = requireText(productId, "Product ID", false);
      this.name = requireText(name, "Name", true);
      this.category = requireText(category, "Category", true);
      this.price = requirePrice(price);
      this.available = available;
  }
  public Product(Product other){
      if(other == null){ throw new InvalidInputException("Product is required."); }
      this.productId = other.getProductId();
      this.name = other.getName();
      this.category = other.getCategory();
      this.price = other.getPrice();
      this.available = other.isAvailable();
  }
  public String getProductId(){
      return productId;
  }
  public String getName(){
      return name;
  }
  public String getCategory(){
      return category;
  }
  public double getPrice(){
      return price;
  }
  public boolean isAvailable(){
      return available;
  }
  public void setName(String name){
      this.name = requireText(name, "Name", true);
  }
  public void setCategory(String category){
      this.category = requireText(category, "Category", true);
  }
  public void updatePrice(double newPrice){
      price = requirePrice(newPrice);
  }
  public void activate(){
      available = true;
  }
  public void deactivate(){
      available = false;
  }
  private static String requireText(String value, String fieldName, boolean noComma){
      if(value == null || value.trim().isEmpty()){
          throw new InvalidInputException(fieldName + " must not be blank.");
      }
      String clean = value.trim();
      if(noComma && clean.contains(",")){
          throw new InvalidInputException(fieldName + " cannot contain a comma.");
      }
      return clean;
  }
  private static double requirePrice(double price){
      if(!Double.isFinite(price) || price <= 0){
          throw new InvalidInputException("Price must be a positive number.");
      }
      return Math.round(price * 100.0) / 100.0;
  }
  @Override
  public String toString(){
      return String.format(Locale.US, "%s | %s | %s | EGP %.2f | %s", productId, name, category, price, available ? "Available" : "Unavailable");
  }
}
