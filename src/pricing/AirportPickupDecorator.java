package pricing;

import model.DateRange;
import model.Room;

import java.math.BigDecimal;

public final class AirportPickupDecorator extends PriceDecorator {
    private static final BigDecimal CHARGE = new BigDecimal("20.00");

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal subtotal(Room room, DateRange stay) {
        return wrapped.subtotal(room, stay).add(CHARGE);
    }
}
