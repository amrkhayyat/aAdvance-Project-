
package payment;

import com.thirdparty.PayFastClient;
import model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

public class PayFastAdapter implements PaymentGateway {

    private static final BigDecimal MAX_PAYMENT =
            new BigDecimal("5000.00");

    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = Objects.requireNonNull(client);
        this.merchantKey = Objects.requireNonNull(merchantKey);
    }

    @Override
    public String providerKey() {
        return "PAYFAST";
    }

    @Override
    public PaymentResult pay(Money amount) {

        Objects.requireNonNull(amount, "Amount cannot be null");

        BigDecimal paymentAmount = amount.getAmount()
                .setScale(2, RoundingMode.HALF_UP);

        if (paymentAmount.compareTo(MAX_PAYMENT) > 0) {
            return new PaymentResult(
                    false,
                    null,
                    "Payment declined: exceeds PayFast limit of $5000."
            );
        }

        long amountInCents = paymentAmount
                .multiply(new BigDecimal("100"))
                .longValueExact();

        String currencyIso = amount.getCurrency().getCurrencyCode();

        try {

            int result = client.makeTxn(
                    merchantKey,
                    amountInCents,
                    currencyIso
            );

            if (result == 0) {
                String localReference = "PF-LOCAL-" + UUID.randomUUID();

                return new PaymentResult(
                        true,
                        localReference,
                        "Payment successful"
                );
            }

            if (result == 402) {
                return new PaymentResult(
                        false,
                        null,
                        "Payment declined: invalid amount."
                );
            }

            if (result == 451) {
                return new PaymentResult(
                        false,
                        null,
                        "Payment declined: transaction exceeds PayFast limit."
                );
            }

            return new PaymentResult(
                    false,
                    null,
                    "Payment declined: provider error."
            );

        } catch (RuntimeException e) {

            return new PaymentResult(
                    false,
                    null,
                    "Payment failed due to a PayFast provider error."
            );
        }
    }

    @Override
    public PaymentResult refund(String transactionId, Money amount) {

        Objects.requireNonNull(transactionId, "Transaction ID cannot be null");
        Objects.requireNonNull(amount, "Amount cannot be null");

        long amountInCents = amount.getAmount()
                .setScale(2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .longValueExact();

        try {

            int result = client.reverseTxn(
                    merchantKey,
                    amountInCents
            );

            if (result == 0) {
                return new PaymentResult(
                        true,
                        transactionId,
                        "Refund successful"
                );
            }

            if (result == 402) {
                return new PaymentResult(
                        false,
                        transactionId,
                        "Refund declined: invalid amount."
                );
            }

            return new PaymentResult(
                    false,
                    transactionId,
                    "Refund declined: provider error."
            );

        } catch (RuntimeException e) {

            return new PaymentResult(
                    false,
                    transactionId,
                    "Refund failed due to a PayFast provider error."
            );
        }
    }
}
