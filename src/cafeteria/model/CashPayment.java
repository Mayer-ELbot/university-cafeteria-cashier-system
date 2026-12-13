/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package  cafeteria.model;

import cafeteria.exception.InvalidInputException;
import java.util.Locale;

public class CashPayment extends Payment {
    private final double amountReceived;
    private double changeDue;

    public CashPayment(String orderNumber, double amountDue, double amountReceived) throws InvalidInputException {
        super(orderNumber, amountDue);
        if (!Double.isFinite(amountReceived) || amountReceived < 0) {
            throw new InvalidInputException("Cash received must be zero or more.");
        }
        this.amountReceived = amountReceived;
    }

    @Override
    public boolean process() {
        if (amountReceived < getAmountDue()) {
            markFailure("Insufficient cash");
            return false;
        }
        changeDue = Math.round((amountReceived - getAmountDue()) * 100.0) / 100.0;
        markSuccess("Cash accepted");
        return true;
    }

    public double getChangeDue() {
        return changeDue;
    }

    @Override
    public String getSummary() {
        return String.format(Locale.US, "Cash received %.2f change %.2f",
                amountReceived, changeDue);
    }
}