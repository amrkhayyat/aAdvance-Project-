package payment;

import model.Money;

public interface PaymentGateway {

    PaymentResult pay(Money amount);
    PaymentResult refund(String transactionId, Money amount);

    default String providerKey() {
        return getClass().getSimpleName().toUpperCase(java.util.Locale.ROOT);
    }

}