package pricing;

import model.Money;
import model.Booking;

import java.math.BigDecimal;

public class RamadanPricingStrategy implements PricingStrategy {

    @Override
    public Money apply(Money basePrice, Booking booking) {

        Money adjustedPrice = basePrice;

        adjustedPrice = adjustedPrice.multiply(new BigDecimal("0.85"));

        adjustedPrice = adjustedPrice.multiply(new BigDecimal("1.16"));

        return adjustedPrice.round();
    }
}