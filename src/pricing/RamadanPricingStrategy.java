package pricing;

import model.DateRange;
import model.Guest;
import model.Money;

import java.math.BigDecimal;
import java.util.Objects;

/** Ramadan policy replaces all standard adjustments. */
public final class RamadanPricingStrategy implements PricingStrategy {
    private static final BigDecimal RAMADAN = new BigDecimal("0.85");
    private static final BigDecimal VAT = new BigDecimal("1.16");

    @Override
    public Money apply(Money subtotal, Guest guest, DateRange stay) {
        Objects.requireNonNull(subtotal, "Subtotal cannot be null.");
        Objects.requireNonNull(guest, "Guest cannot be null.");
        Objects.requireNonNull(stay, "Stay cannot be null.");
        return Money.of(subtotal.getAmount().multiply(RAMADAN).multiply(VAT),
                subtotal.getCurrency()).round();
    }
}
