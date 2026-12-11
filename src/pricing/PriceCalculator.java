
package pricing;

import model.DateRange;
import model.Room;

import java.math.BigDecimal;

public interface PriceCalculator {

    BigDecimal subtotal(Room room, DateRange stay);

}
