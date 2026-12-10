
package pricing;

import model.Money;
import model.Booking;

import java.util.Objects;

public class PricingPolicyManager {

    private PricingStrategy activeStrategy;

    public PricingPolicyManager(PricingStrategy initialStrategy) {
        this.activeStrategy = Objects.requireNonNull(
                initialStrategy,
                "Initial pricing strategy cannot be null"
        );
    }

    public void setPricingStrategy(PricingStrategy strategy) {
        this.activeStrategy = Objects.requireNonNull(
                strategy,
                "Pricing strategy cannot be null"
        );
    }

    public Money calculatePrice(Money basePrice, Booking booking) {
        Objects.requireNonNull(basePrice, "Base price cannot be null");
        Objects.requireNonNull(booking, "Booking cannot be null");

        return activeStrategy.apply(basePrice, booking);
    }
}
