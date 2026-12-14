package cafeteria.model;

import cafeteria.exception.InvalidInputException;

public abstract class User {
  private final String userId;
  private final String username;
  private String password;
  private String fullName;
  private boolean active;

  public User(String userId, String username, String password, String fullName){
      this.userId = requireText(userId);
      this.username = requireText(username);
      this.password = requireText(password);
      this.fullName = requireText(fullName);
      active = true;
  }
  public String getUsername(){
      return username;
  }
  public String getPassword(){
      return password;
  }
  public String getUserId(){
      return userId;
  }
  public String getFullName(){
      return fullName;
  }
  public boolean isActive(){
      return active;
  }
  public boolean checkPassword(String candidate){
      return candidate != null && candidate.equals(password);
  }
  public void changePassword(String newPassword){
      if(newPassword == null || newPassword.trim().length() < 4){
          throw new InvalidInputException("Password must contain at least four characters.");
      }
      password = newPassword;
  }
  public void activate(){
      active = true;
  }
  public void deactivate(){
      active = false;
  }
  public abstract boolean canManageMenu();
  public abstract boolean canOperateCashier();
  public abstract String getRoleName();
  private static String requireText(String text){
      if(text == null || text.isBlank()){
          throw new InvalidInputException("User details cannot be blank.");
      }
      return text.trim();
  }
  @Override
  public String toString(){
      return "User ID: "+userId+"|Username: "+username;
  }
}
