package pricing;

	  import model.Money;
	  import java.math.BigDecimal;
	  import java.util.Currency;
	  import model.Room;
	  public class AirportPickupDecorator implements PriceCalculator {
	  private final  PriceCalculator wrapped;

	  public  AirportPickupDecorator(PriceCalculator wrapped){
	  	this.wrapped=wrapped;
	  }
	  @Override
	  public Money calculate(Room room, int nights) {
	  	Money pickupCost = Money.of(
	  		    new BigDecimal("20"),
	  		    Currency.getInstance("USD")
	  		);
	  	Money basePrice = wrapped.calculate(room, nights);
	  	return basePrice.add(pickupCost);
	  }

	  }
