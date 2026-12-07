/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafeteria.model;

/**
 *
 * @author Rokai
 */
public class Cashier extends User {
    private  int shiftNumber;
    public Cashier(String username,String password,int id,int shiftNumber){
        super(id ,username,password);
        this.shiftNumber = shiftNumber;
    }
    public int getShiftNumber(){
        return shiftNumber;
    }
}
