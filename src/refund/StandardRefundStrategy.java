
package refund;

import model.Money;
import model.Booking;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class StandardRefundStrategy implements RefundStrategy {

    private final Clock clock;

    public StandardRefundStrategy(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Money calculateRefund(Booking booking, Money paidAmount) {

        Objects.requireNonNull(booking, "Booking cannot be null");
        Objects.requireNonNull(paidAmount, "Paid amount cannot be null");

        long daysBeforeCheckIn = ChronoUnit.DAYS.between(
                LocalDate.now(clock),
                booking.getDates().checkIn()
        );

        if (daysBeforeCheckIn >= 7) {
            return paidAmount.round();
        }

        if (daysBeforeCheckIn >= 2) {
            return paidAmount
                    .multiply(new BigDecimal("0.50"))
                    .round();
        }

        return paidAmount
                .multiply(BigDecimal.ZERO)
                .round();
    }
}
