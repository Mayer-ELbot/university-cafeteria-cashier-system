package cafeteria.model;

public class NoDiscount implements Discount {
    @Override
    public String getName(){
        return "No Discount";
    }
    @Override
    public double calculateDiscount(double subtotal){
        return 0.0;
    }
    public double applyDiscount(double total){
        return total;
    }
}
