package pricing;

import java.math.BigDecimal;
import model.Room;
import java.util.Currency;

import model.Money;

public class BasePriceCalculator implements PriceCalculator {

    @Override
    public Money calculate(Room room, int nights) {

        BigDecimal nightlyPrice = room.getNightlyBasePrice();
        BigDecimal oneTimePrice = room.getOneTimeBasePrice();

        BigDecimal total = nightlyPrice
                .multiply(BigDecimal.valueOf(nights))
                .add(oneTimePrice);

        return Money.of(total, Currency.getInstance("USD"));
    }
}