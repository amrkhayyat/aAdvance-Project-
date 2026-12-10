package pricing;

import model.Money;
import model.Booking;
import model.MembershipLevel;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public Money apply(Money basePrice, Booking booking) {

        Money adjustedPrice = basePrice;

        int month = booking.getCheckIn().getMonthValue();

        if (month == 7 || month == 8) {
            adjustedPrice = adjustedPrice.multiply(new BigDecimal("1.20"));
        }

        long nights = ChronoUnit.DAYS.between(
                booking.getCheckIn(),
                booking.getCheckOut()
        );

        if (nights >= 7) {
            adjustedPrice = adjustedPrice.multiply(new BigDecimal("0.90"));
        }
        if (booking.getGuest().getMembershipLevel() == MembershipLevel.SILVER) {
            adjustedPrice = adjustedPrice.multiply(new BigDecimal("0.95"));

        } else if (booking.getGuest().getMembershipLevel() == MembershipLevel.GOLD) {
            adjustedPrice = adjustedPrice.multiply(new BigDecimal("0.90"));
        }
        adjustedPrice = adjustedPrice.multiply(new BigDecimal("1.16"));

        return adjustedPrice.round();



   
    }
}