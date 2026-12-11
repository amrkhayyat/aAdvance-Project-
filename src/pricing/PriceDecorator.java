package pricing;

import java.util.Objects;

/** Base decorator that guarantees a valid wrapped calculator. */
public abstract class PriceDecorator implements PriceCalculator {
    protected final PriceCalculator wrapped;

    protected PriceDecorator(PriceCalculator wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "Wrapped calculator is required.");
    }
}
