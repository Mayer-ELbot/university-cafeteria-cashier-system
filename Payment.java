package cafeteria.model;

import cafeteria.exception.InvalidInputException;

public abstract class Payment {
    private static int nextPaymentNumber = 1;
    private final String paymentId;
    private final String orderNumber;
    private final double amountDue;
    private boolean success;
    private String message = "Not processed";

    protected Payment(String orderNumber, double amountDue){
        if(orderNumber == null || orderNumber.isBlank() || !Double.isFinite(amountDue) || amountDue < 0){
            throw new InvalidInputException("Invalid payment details.");
        }
        this.paymentId = "PAY-" + nextPaymentNumber++;
        this.orderNumber = orderNumber;
        this.amountDue = Math.round(amountDue * 100.0) / 100.0;
    }
    public String getPaymentId(){ return paymentId; }
    public String getOrderNumber(){ return orderNumber; }
    public double getAmountDue(){ return amountDue; }
    public String getMessage(){ return message; }
    public boolean isSuccess(){ return success; }
    protected void markSuccess(String message){
        success = true;
        this.message = message;
    }
    protected void markFailure(String message){
        success = false;
        this.message = message;
    }
    public abstract boolean process();
    public abstract String getSummary();
}
