
	package pricing;

	  import model.Money;
	  import java.math.BigDecimal;
	  import java.util.Currency;
	  import model.Room;
	  public class LateCheckoutDecorator implements PriceCalculator {
	  private final  PriceCalculator wrapped;

	  public  LateCheckoutDecorator(PriceCalculator wrapped){
	  	this.wrapped=wrapped;
	  }
	  @Override
	  public Money calculate(Room room, int nights) {
		  Money lateCheckoutCost = Money.of(
	  		    new BigDecimal("25"),
	  		    Currency.getInstance("USD")
	  		);
	  	Money basePrice = wrapped.calculate(room, nights);
	  	return basePrice.add(lateCheckoutCost);
	  }

	  }

