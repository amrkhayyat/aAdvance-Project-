package pricing;

import model.Money;
import model.Room;

public interface PriceCalculator {

    Money calculate(Room room, int nights);

}