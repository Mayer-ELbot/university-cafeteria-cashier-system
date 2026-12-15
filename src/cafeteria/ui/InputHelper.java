package cafeteria.ui;

import cafeteria.model.CardPayment;
import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner = new Scanner(System.in);
    public String readNonEmptyString(String prompt){
        while(true){
            String value = readLine(prompt);
            if(value.isEmpty()){ System.out.println("Input cannot be empty."); }
            else if(value.contains(",")){ System.out.println("Commas are not allowed."); }
            else { return value; }
        }
    }
    public int readIntInRange(String prompt, int minimum, int maximum){
        while(true){
            try{
                int value = Integer.parseInt(readLine(prompt));
                if(value >= minimum && value <= maximum){ return value; }
            } catch(NumberFormatException e){ System.out.println("That is not a whole number."); }
            System.out.printf("Enter a whole number from %d to %d.%n", minimum, maximum);
        }
    }
    public double readPositiveDouble(String prompt){ return readDouble(prompt, false); }
    public double readNonNegativeDouble(String prompt){ return readDouble(prompt, true); }
    public String readFourDigits(String prompt){
        while(true){
            String value = readLine(prompt);
            if(CardPayment.hasFourDigits(value)){ return value; }
            System.out.println("Enter exactly four digits.");
        }
    }
    private double readDouble(String prompt, boolean allowZero){
        String errorMessage = "Enter a positive number.";
        if(allowZero){ errorMessage = "Enter zero or a positive number."; }
        while(true){
            try{
                double value = Double.parseDouble(readLine(prompt));
                if(Double.isFinite(value) && (value > 0 || (allowZero && value == 0))){ return value; }
            } catch(NumberFormatException e){ System.out.println("That is not a number."); }
            System.out.println(errorMessage);
        }
    }
    private String readLine(String prompt){
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
