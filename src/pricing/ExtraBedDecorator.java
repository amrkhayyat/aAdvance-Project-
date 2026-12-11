package pricing;

import model.DateRange;
import model.Room;

import java.math.BigDecimal;

public final class ExtraBedDecorator extends PriceDecorator {
    private static final BigDecimal NIGHTLY_CHARGE = new BigDecimal("15.00");

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal subtotal(Room room, DateRange stay) {
        return wrapped.subtotal(room, stay)
                .add(NIGHTLY_CHARGE.multiply(BigDecimal.valueOf(stay.nights())));
    }
}
