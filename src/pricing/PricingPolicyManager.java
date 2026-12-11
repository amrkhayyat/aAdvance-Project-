package pricing;

import model.DateRange;
import model.Guest;
import model.Money;

import java.util.Objects;

/** Holds the active pricing strategy and supports runtime policy switching. */
public final class PricingPolicyManager {
    private PricingStrategy activeStrategy;

    public PricingPolicyManager(PricingStrategy initialStrategy) {
        setPricingStrategy(initialStrategy);
    }

    public void setPricingStrategy(PricingStrategy strategy) {
        this.activeStrategy = Objects.requireNonNull(strategy, "Pricing strategy cannot be null.");
    }

    public PricingStrategy getActiveStrategy() {
        return activeStrategy;
    }

    public Money calculatePrice(Money subtotal, Guest guest, DateRange stay) {
        Objects.requireNonNull(subtotal, "Subtotal cannot be null.");
        Objects.requireNonNull(guest, "Guest cannot be null.");
        Objects.requireNonNull(stay, "Stay cannot be null.");
        return activeStrategy.apply(subtotal, guest, stay);
    }
}
