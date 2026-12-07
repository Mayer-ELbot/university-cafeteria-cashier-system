/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author Rokai
 */
public abstract class User {
  private  int id;
  private String username;
  private  String password;
  public User(int id, String username, String password){
      this.id=id;
      this.password=password;
      this.username=username;
      
  }
  public String getUsername(){
      return username;
  }
  public String getPassword(){
      return password;
  }
  public int getId(){
      return id;
  }
  @Override
  public String toString(){
      return "ID: "+id+"|Username: "+username;
  }
    
}
