
package payment;

import model.Money;
import java.util.Objects;

public class PaymentService {

    private PaymentGateway activeGateway;

    public PaymentService(PaymentGateway activeGateway) {
        this.activeGateway = Objects.requireNonNull(
                activeGateway,
                "Payment gateway cannot be null"
        );
    }

    public void setPaymentGateway(PaymentGateway gateway) {
        this.activeGateway = Objects.requireNonNull(
                gateway,
                "Payment gateway cannot be null"
        );
    }

    public PaymentResult processPayment(Money amount) {
        Objects.requireNonNull(amount, "Amount cannot be null");

        return activeGateway.pay(amount);
    }

    public PaymentResult retryPayment(Money amount) {
        Objects.requireNonNull(amount, "Amount cannot be null");

        return activeGateway.pay(amount);
    }

    public PaymentResult processRefund(
            PaymentGateway originalGateway,
            String transactionId,
            Money amount
    ) {
        Objects.requireNonNull(
                originalGateway,
                "Original gateway cannot be null"
        );

        Objects.requireNonNull(
                transactionId,
                "Transaction ID cannot be null"
        );

        Objects.requireNonNull(amount, "Amount cannot be null");

        return originalGateway.refund(transactionId, amount);
    }
}
