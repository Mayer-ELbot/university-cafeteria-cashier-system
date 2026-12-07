/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author Rokai
 */
public class Admin extends User {
    private String role;
    
    public Admin(String username ,String password , int id ,String role){
        super(id , username , password);
        this.role=role;
        
    }
    public String getRole(){
        return role;
    }
    
}
