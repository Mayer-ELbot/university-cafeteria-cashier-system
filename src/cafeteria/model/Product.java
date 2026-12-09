/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;
import cafeteria.exception.InvalidInputException;
/**
 *
 * @author Rokai
 */
public class Product {
  private int id;
  private String name;
  private int quantity;
  private double price;
  
  
  public Product (String name,int id ,int quantity,double price ){
   this.id=id;
   this.name=name;
   this.price=price;
   this.quantity=quantity;
   
  }
  public String getName(){
      return name;
  }
  public double getPrice(){
      return price;
  }
  public int getQuantity(){
      return quantity;
  }
  public int getId(){
      return id;
  }
  
  public void setName(String name ){
      this.name=name;
  }
  public void setPrice(double price) throws InvalidInputException{
      if(price >0){
          this.price=price;
      }
      else{
          throw new  InvalidInputException("Invaild price");
      }
  }
  public void setQuantity(int quantity) throws InvalidInputException{
      if( quantity>=0){
          this.quantity=quantity;
      }
      else{
          throw new InvalidInputException("Invalid quantity");
      }
  }
  @Override
  public String toString( ){
      return "Product ID: " + id+"| Name: "+name +"| Quantity: "+quantity+"| Price: " +price; 
  }
  public Product(Product other){
      this.id=other.getId();
      this.name=other.getName();
      this.price=other.getPrice();
      this.quantity=other.getQuantity();
      
  } 
}
