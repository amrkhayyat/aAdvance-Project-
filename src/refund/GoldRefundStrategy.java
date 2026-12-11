package refund;

import model.Money;
import model.Booking;

public class GoldRefundStrategy implements RefundStrategy {

    @Override
    public Money calculateRefund(Booking booking, Money paidAmount) {

        return paidAmount.round();

    }
}