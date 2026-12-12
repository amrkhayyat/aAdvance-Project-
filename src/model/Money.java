
package model;

import java.util.Currency;
import java.util.Objects;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    private final BigDecimal amount;
    private final Currency currency;

    private Money(BigDecimal amount, Currency currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");

        return new Money(amount, currency);
    }

    public Money add(Money other) {
        checkCurrency(other);

        return Money.of(
                this.amount.add(other.amount),
                this.currency
        );
    }

    public Money multiply(BigDecimal factor) {
        Objects.requireNonNull(factor, "Factor cannot be null");

        return Money.of(
                this.amount.multiply(factor),
                this.currency
        );
    }

    public Money subtract(Money other) {
        checkCurrency(other);

        return Money.of(
                this.amount.subtract(other.amount),
                this.currency
        );
    }

    public Money round() {
        return Money.of(
                this.amount.setScale(2, RoundingMode.HALF_UP),
                this.currency
        );
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Currency getCurrency() {
        return this.currency;
    }

    @Override
    public String toString() {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || other.getClass() != Money.class) return false;
        Money money = (Money) other;
        return currency.equals(money.currency) && amount.compareTo(money.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    private void checkCurrency(Money other) {
        Objects.requireNonNull(other, "Money cannot be null");

        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currencies must match"
            );
        }
    }
}
