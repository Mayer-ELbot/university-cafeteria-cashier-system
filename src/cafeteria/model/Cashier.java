package cafeteria.model;

public class Cashier extends User {
    public Cashier(String userId, String username, String password, String fullName){
        super(userId, username, password, fullName);
    }
    @Override
    public boolean canManageMenu(){
        return false;
    }
    @Override
    public boolean canOperateCashier(){
        return true;
    }
    @Override
    public String getRoleName(){
        return "Cashier";
    }
}
