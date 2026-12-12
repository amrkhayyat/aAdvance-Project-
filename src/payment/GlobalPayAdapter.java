
package payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

public class GlobalPayAdapter implements PaymentGateway {

    private static final BigDecimal MAX_PAYMENT =
            new BigDecimal("3000.00");

    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        this.gateway = Objects.requireNonNull(gateway);
        this.apiToken = Objects.requireNonNull(apiToken);
    }

    @Override
    public String providerKey() {
        return "GLOBALPAY";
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
                    "Payment declined: over the transaction limit (GlobalPay limit is $3000)."
            );
        }

        try {
            String reference = "HOTEL-" + UUID.randomUUID();

            String transactionId = gateway.charge(
                    apiToken,
                    paymentAmount,
                    amount.getCurrency().getCurrencyCode(),
                    reference
            );

            return new PaymentResult(
                    true,
                    transactionId,
                    "Payment successful"
            );

        } catch (GlobalPayException e) {

            return new PaymentResult(
                    false,
                    null,
                    "Payment declined by GlobalPay."
            );

        } catch (RuntimeException e) {

            return new PaymentResult(
                    false,
                    null,
                    "Payment failed due to a GlobalPay provider error."
            );
        }
    }

    @Override
    public PaymentResult refund(String transactionId, Money amount) {

        Objects.requireNonNull(transactionId, "Transaction ID cannot be null");
        Objects.requireNonNull(amount, "Amount cannot be null");

        try {
            gateway.refund(
                    apiToken,
                    transactionId,
                    amount.getAmount().setScale(2, RoundingMode.HALF_UP)
            );

            return new PaymentResult(
                    true,
                    transactionId,
                    "Refund successful"
            );

        } catch (GlobalPayException e) {

            return new PaymentResult(
                    false,
                    transactionId,
                    "Refund declined by GlobalPay."
            );

        } catch (RuntimeException e) {

            return new PaymentResult(
                    false,
                    transactionId,
                    "Refund failed due to a GlobalPay provider error."
            );
        }
    }
}
