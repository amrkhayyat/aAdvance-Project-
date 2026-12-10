
package pricing;

import model.Money;

import java.util.Objects;

public final class BookingPriceSnapshot {

    private final Money finalPrice;

    public BookingPriceSnapshot(Money finalPrice) {
        this.finalPrice = Objects.requireNonNull(
                finalPrice,
                "Final price cannot be null"
        );
    }

    public Money getFinalPrice() {
        return finalPrice;
    }
}
