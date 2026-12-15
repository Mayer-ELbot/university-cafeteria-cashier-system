package cafeteria.service;

import cafeteria.model.Admin;
import cafeteria.model.Cashier;
import cafeteria.model.User;
import java.util.ArrayList;

public class AuthService {
    private final ArrayList<User> users = new ArrayList<>();
    private User currentUser;

    public AuthService(){
        users.add(new Admin("U-1", "admin", "admin123", "Demo admin"));
        users.add(new Cashier("U-2", "cashier", "cashier123", "Demo cashier"));
    }
    public User login(String username, String password){
        currentUser = null;
        if(username == null || password == null){
            return null;
        }
        String requestedName = username.trim();
        for(User user : users){
            if(user.getUsername().equalsIgnoreCase(requestedName)){
                if(user.isActive() && user.checkPassword(password)){
                    currentUser = user;
                }
                return currentUser;
            }
        }
        return null;
    }
    public User getCurrentUser(){
        return currentUser;
    }
    public void logout(){
        currentUser = null;
    }
}
