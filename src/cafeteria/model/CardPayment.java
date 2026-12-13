/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package cafeteria.model;

import cafeteria.exception.InvalidInputException;

public class CardPayment extends Payment {
    private final String cardHolder;
    private final String last4Digits;
    private final boolean simulatedApproved;

    public CardPayment(String orderNumber, double amountDue, String cardHolder,
            String last4Digits, boolean simulatedApproved) throws InvalidInputException {
        super(orderNumber, amountDue);
        if (cardHolder == null || cardHolder.isBlank() || cardHolder.contains(",")
                || !hasFourDigits(last4Digits)) {
            throw new InvalidInputException("Enter a demo card holder and exactly four digits.");
        }
        this.cardHolder = cardHolder.trim();
        this.last4Digits = last4Digits;
        this.simulatedApproved = simulatedApproved;
    }

    public static boolean hasFourDigits(String value) {
        if (value == null || value.length() != 4) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char digit = value.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean process() {
        if (!simulatedApproved) {
            markFailure("Card declined");
            return false;
        }
        if ("0000".equals(last4Digits)) {
            markFailure("Card rejected");
            return false;
        }
        markSuccess("Card approved");
        return true;
    }

    @Override
    public String getSummary() {
        return "Card (" + cardHolder + " ****" + last4Digits + ")";
    }
}

