package refund;

import model.Money;
import model.Booking;

public interface RefundStrategy {

    Money calculateRefund(Booking booking, Money paidAmount);

}