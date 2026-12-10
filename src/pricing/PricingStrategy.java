
package pricing;

import model.Money;
import model.Booking;

public interface PricingStrategy {

	Money apply(Money basePrice, Booking booking);
}