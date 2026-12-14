package cafeteria.model;

import cafeteria.exception.InvalidInputException;

public class CardPayment extends Payment {
    private final String cardHolder;
    private final String last4Digits;
    private final boolean simulatedApproved;
    public CardPayment(String orderNumber, double amountDue, String cardHolder, String last4Digits, boolean simulatedApproved){
        super(orderNumber, amountDue);
        if(cardHolder == null || cardHolder.isBlank() || !hasFourDigits(last4Digits)){
            throw new InvalidInputException("Invalid demo card details.");
        }
        this.cardHolder = cardHolder.trim();
        this.last4Digits = last4Digits;
        this.simulatedApproved = simulatedApproved;
    }
    public static boolean hasFourDigits(String value){
        if(value == null || value.length() != 4){ return false; }
        for(int i = 0; i < value.length(); i++){
            if(value.charAt(i) < '0' || value.charAt(i) > '9'){ return false; }
        }
        return true;
    }
    @Override
    public boolean process(){
        if(!simulatedApproved || last4Digits.equals("0000")){
            markFailure("Card payment was declined.");
            return false;
        }
        markSuccess("Demo card payment approved.");
        return true;
    }
    public String getCardHolder(){ return cardHolder; }
    public String getLast4Digits(){ return last4Digits; }
    @Override
    public String getSummary(){
        return "Card: " + cardHolder + " | **** " + last4Digits;
    }
}
