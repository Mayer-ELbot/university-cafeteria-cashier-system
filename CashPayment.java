package cafeteria.model;

import cafeteria.exception.InvalidInputException;
import java.util.Locale;

public class CashPayment extends Payment {
    private final double amountReceived;
    private double changeDue;
    public CashPayment(String orderNumber, double amountDue, double amountReceived){
        super(orderNumber, amountDue);
        if(!Double.isFinite(amountReceived) || amountReceived < 0){
            throw new InvalidInputException("Cash received must be zero or positive.");
        }
        this.amountReceived = amountReceived;
    }
    @Override
    public boolean process(){
        if(amountReceived < getAmountDue()){
            changeDue = 0;
            markFailure("Insufficient cash. Amount due is EGP " + String.format(Locale.US, "%.2f", getAmountDue()));
            return false;
        }
        changeDue = Math.round((amountReceived - getAmountDue()) * 100.0) / 100.0;
        markSuccess("Cash payment accepted.");
        return true;
    }
    public double getChangeDue(){ return changeDue; }
    @Override
    public String getSummary(){
        return String.format(Locale.US, "Cash received EGP %.2f | Change EGP %.2f", amountReceived, changeDue);
    }
}
