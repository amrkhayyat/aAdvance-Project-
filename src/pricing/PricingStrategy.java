package pricing;

import model.DateRange;
import model.Guest;
import model.Money;

/** Applies one complete pricing policy to an unrounded subtotal. */
public interface PricingStrategy {
    Money apply(Money subtotal, Guest guest, DateRange stay);
}
