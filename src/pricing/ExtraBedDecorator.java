package pricing;

import model.Money;
import java.math.BigDecimal;
import java.util.Currency;
import model.Room;
public class ExtraBedDecorator implements PriceCalculator {
private final  PriceCalculator wrapped;
public  ExtraBedDecorator(PriceCalculator wrapped){
	this.wrapped=wrapped;
}
@Override
public Money calculate(Room room, int nights) {
	Money extraBedCost = Money.of(
		    new BigDecimal("15").multiply(BigDecimal.valueOf(nights)),
		    Currency.getInstance("USD")
		);
	Money basePrice = wrapped.calculate(room, nights);
	return basePrice.add(extraBedCost);
}

}
