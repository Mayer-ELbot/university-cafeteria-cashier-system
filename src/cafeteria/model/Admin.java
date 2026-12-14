package cafeteria.model;

public class Admin extends User {
    public Admin(String userId, String username, String password, String fullName){
        super(userId, username, password, fullName);
    }
    @Override
    public boolean canManageMenu(){
        return true;
    }
    @Override
    public boolean canOperateCashier(){
        return false;
    }
    @Override
    public String getRoleName(){
        return "Administrator";
    }
}
