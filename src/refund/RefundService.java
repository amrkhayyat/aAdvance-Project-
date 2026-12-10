
package refund;

import model.Money;
import model.Booking;
import model.MembershipLevel;
import payment.PaymentGateway;
import payment.PaymentResult;

import java.util.Objects;

public class RefundService {

    private final RefundStrategy standardStrategy;
    private final RefundStrategy goldStrategy;

    public RefundService(
            RefundStrategy standardStrategy,
            RefundStrategy goldStrategy
    ) {
        this.standardStrategy = Objects.requireNonNull(standardStrategy);
        this.goldStrategy = Objects.requireNonNull(goldStrategy);
    }

    public Money calculateRefund(Booking booking, Money paidAmount) {

        Objects.requireNonNull(booking, "Booking cannot be null");
        Objects.requireNonNull(paidAmount, "Paid amount cannot be null");

        if (booking.getGuest().getMembershipLevel() == MembershipLevel.GOLD) {
            return goldStrategy.calculateRefund(booking, paidAmount);
        }

        return standardStrategy.calculateRefund(booking, paidAmount);
    }

    public PaymentResult processRefund(
            Booking booking,
            Money paidAmount,
            PaymentGateway originalGateway,
            String transactionId
    ) {

        Objects.requireNonNull(originalGateway, "Original gateway cannot be null");
        Objects.requireNonNull(transactionId, "Transaction ID cannot be null");

        Money refundAmount = calculateRefund(booking, paidAmount);

        if (refundAmount.getAmount().signum() <= 0) {
            return new PaymentResult(
                    false,
                    transactionId,
                    "No refund is available for this booking."
            );
        }

        return originalGateway.refund(transactionId, refundAmount);
    }
}
