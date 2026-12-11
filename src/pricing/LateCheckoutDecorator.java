package pricing;

import model.DateRange;
import model.Room;

import java.math.BigDecimal;

public final class LateCheckoutDecorator extends PriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("25.00");

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal subtotal(Room room, DateRange stay) {
        return wrapped.subtotal(room, stay).add(CHARGE);
    }
}
