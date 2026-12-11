package pricing;

import error.InvalidBookingException;
import model.BookingExtra;
import model.DateRange;
import model.Guest;
import model.Money;
import model.Room;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Coordinates base/extra calculations and delegates policy adjustments to PricingStrategy. */
public final class PricingService {
    private static final Currency CURRENCY = Currency.getInstance("USD");

    private final PricingPolicyManager policyManager;
    private final PriceCalculator base;
    private final Map<BookingExtra, UnaryOperator<PriceCalculator>> extras;

    public PricingService(PricingStrategy initialStrategy, PriceCalculator base,
                          Map<BookingExtra, UnaryOperator<PriceCalculator>> extras) {
        this.policyManager = new PricingPolicyManager(initialStrategy);
        this.base = Objects.requireNonNull(base, "Base calculator is required.");
        this.extras = Map.copyOf(Objects.requireNonNull(extras, "Extras configuration is required."));
    }

    public void useStrategy(PricingStrategy strategy) {
        policyManager.setPricingStrategy(strategy);
    }

    public PricingPolicyManager policyManager() {
        return policyManager;
    }

    public Money quote(Guest guest, Room room, DateRange stay, Set<BookingExtra> selectedExtras) {
        Objects.requireNonNull(guest, "Guest is required.");
        Objects.requireNonNull(room, "Room is required.");
        Objects.requireNonNull(stay, "Stay period is required.");
        Objects.requireNonNull(selectedExtras, "Selected extras are required.");

        PriceCalculator calculator = base;
        for (BookingExtra extra : selectedExtras) {
            UnaryOperator<PriceCalculator> decorator = extras.get(extra);
            if (decorator == null) {
                throw new InvalidBookingException("No price is configured for " + extra + ".");
            }
            calculator = decorator.apply(calculator);
        }

        BigDecimal subtotal = calculator.subtotal(room, stay);
        Money unroundedSubtotal = Money.of(subtotal, CURRENCY);
        return policyManager.calculatePrice(unroundedSubtotal, guest, stay);
    }
}
