package model;

import java.math.BigDecimal;
import java.util.Currency;

public class MoneyTest {

    public static void main(String[] args) {

        Currency usd = Currency.getInstance("USD");

        Money first = Money.of(new BigDecimal("100"), usd);
        Money second = Money.of(new BigDecimal("50"), usd);

        System.out.println("Addition: " +
                first.add(second).getAmount());

        System.out.println("Subtraction: " +
                first.subtract(second).getAmount());

        System.out.println("Multiplication: " +
                first.multiply(new BigDecimal("1.20")).getAmount());

        Money price = Money.of(new BigDecimal("10.555"), usd);

        System.out.println("Rounding: " +
                price.round().getAmount());
        Money euro = Money.of(
        	    new BigDecimal("50"),
        	    Currency.getInstance("EUR")
        	);

        	try {
        	    first.add(euro);
        	} catch (IllegalArgumentException e) {
        	    System.out.println("Currency validation: OK");
        	}
        	Money result = first.add(second);

        	System.out.println("Result: " + result.getAmount());
        	System.out.println("First remains: " + first.getAmount());
    }
    
    
}