package pricing;

import model.DateRange;
import model.Guest;
import model.MembershipLevel;
import model.Money;

import java.math.BigDecimal;
import java.time.Month;
import java.util.Objects;

/** Standard policy: summer, long-stay, membership, VAT, then HALF_UP rounding. */
public final class StandardPricingStrategy implements PricingStrategy {
    private static final BigDecimal SUMMER = new BigDecimal("1.20");
    private static final BigDecimal LONG_STAY = new BigDecimal("0.90");
    private static final BigDecimal SILVER = new BigDecimal("0.95");
    private static final BigDecimal GOLD = new BigDecimal("0.90");
    private static final BigDecimal VAT = new BigDecimal("1.16");

    @Override
    public Money apply(Money subtotal, Guest guest, DateRange stay) {
        Objects.requireNonNull(subtotal, "Subtotal cannot be null.");
        Objects.requireNonNull(guest, "Guest cannot be null.");
        Objects.requireNonNull(stay, "Stay cannot be null.");

        BigDecimal amount = subtotal.getAmount();
        Month month = stay.checkIn().getMonth();
        if (month == Month.JULY || month == Month.AUGUST) amount = amount.multiply(SUMMER);
        if (stay.nights() >= 7) amount = amount.multiply(LONG_STAY);

        MembershipLevel membership = guest.getMembership();
        if (membership == MembershipLevel.SILVER) amount = amount.multiply(SILVER);
        else if (membership == MembershipLevel.GOLD) amount = amount.multiply(GOLD);

        return Money.of(amount.multiply(VAT), subtotal.getCurrency()).round();
    }
}
