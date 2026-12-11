
package pricing;

import model.DateRange;
import model.Room;

import java.math.BigDecimal;
import java.util.Objects;

public final class BasePriceCalculator implements PriceCalculator {

    @Override
    public BigDecimal subtotal(Room room, DateRange stay) {

        Objects.requireNonNull(room, "Room cannot be null.");
        Objects.requireNonNull(stay, "Stay period cannot be null.");

        BigDecimal nightlyPrice = room.nightlyRate();
        BigDecimal oneTimeCharge = room.oneTimeCharge();

        return nightlyPrice
                .multiply(BigDecimal.valueOf(stay.nights()))
                .add(oneTimeCharge);
    }
}
