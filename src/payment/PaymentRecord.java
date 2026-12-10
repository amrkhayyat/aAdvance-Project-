
package payment;

import model.Money;

import java.util.Objects;

public final class PaymentRecord {

    private final Money paidAmount;
    private final PaymentGateway originalGateway;
    private final String transactionId;

    public PaymentRecord(
            Money paidAmount,
            PaymentGateway originalGateway,
            String transactionId
    ) {
        this.paidAmount = Objects.requireNonNull(
                paidAmount,
                "Paid amount cannot be null"
        );

        this.originalGateway = Objects.requireNonNull(
                originalGateway,
                "Original gateway cannot be null"
        );

        this.transactionId = Objects.requireNonNull(
                transactionId,
                "Transaction ID cannot be null"
        );

        if (transactionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Transaction ID cannot be empty"
            );
        }
    }

    public Money getPaidAmount() {
        return paidAmount;
    }

    public PaymentGateway getOriginalGateway() {
        return originalGateway;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
