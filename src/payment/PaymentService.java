package payment;

import error.PaymentDeclinedException;
import model.Booking;
import model.Money;
import model.PaymentReceipt;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Coordinates payment providers and retains the original provider for refunds. */
public class PaymentService {
    private volatile PaymentGateway activeGateway;
    private final Map<String, PaymentGateway> providers = new ConcurrentHashMap<>();
    private final Map<String, PaymentRecord> paymentRecords = new ConcurrentHashMap<>();

    public PaymentService(PaymentGateway activeGateway) {
        this.activeGateway = Objects.requireNonNull(activeGateway, "Payment gateway cannot be null.");
        providers.put(keyFor(activeGateway), activeGateway);
    }

    public synchronized void registerProvider(String key, PaymentGateway gateway) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("Provider key cannot be empty.");
        providers.put(key.trim().toUpperCase(java.util.Locale.ROOT), Objects.requireNonNull(gateway));
    }

    public synchronized void selectProvider(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("Provider key cannot be empty.");
        PaymentGateway selected = providers.get(key.trim().toUpperCase(java.util.Locale.ROOT));
        if (selected == null) throw new IllegalArgumentException("Unknown payment provider: " + key);
        activeGateway = selected;
    }

    public synchronized void setPaymentGateway(PaymentGateway gateway) {
        activeGateway = Objects.requireNonNull(gateway, "Payment gateway cannot be null.");
        providers.put(keyFor(gateway), gateway);
    }

    public PaymentResult processPayment(Money amount) {
        return activeGateway.pay(Objects.requireNonNull(amount));
    }

    public PaymentResult retryPayment(Money amount) {
        return processPayment(amount);
    }

    public PaymentResult processRefund(PaymentGateway originalGateway, String transactionId, Money amount) {
        Objects.requireNonNull(originalGateway);
        if (transactionId == null || transactionId.isBlank()) throw new IllegalArgumentException("Transaction ID cannot be empty.");
        return originalGateway.refund(transactionId, Objects.requireNonNull(amount));
    }

    public PaymentReceipt charge(Booking booking) {
        Objects.requireNonNull(booking, "Booking cannot be null.");
        PaymentGateway gateway = activeGateway;
        Money amount = booking.getTotal();
        PaymentResult result = gateway.pay(amount);
        if (result == null || !result.isSuccessful()) {
            String message = result == null ? "Payment provider returned no result." : result.getMessage();
            throw new PaymentDeclinedException(message == null || message.isBlank() ? "Payment was declined." : message);
        }
        String transactionId = result.getTransactionId();
        if (transactionId == null || transactionId.isBlank()) throw new PaymentDeclinedException("Payment provider returned an invalid transaction ID.");
        paymentRecords.put(transactionId, new PaymentRecord(amount, gateway, transactionId));
        return new PaymentReceipt(keyFor(gateway), transactionId, amount);
    }

    public PaymentResult refund(PaymentReceipt receipt, Money amount) {
        Objects.requireNonNull(receipt, "Payment receipt cannot be null.");
        Objects.requireNonNull(amount, "Refund amount cannot be null.");
        PaymentRecord record = paymentRecords.get(receipt.transactionId());
        if (record == null) throw new IllegalStateException("Original payment record was not found.");
        if (!record.getPaidAmount().getCurrency().equals(amount.getCurrency())) throw new IllegalArgumentException("Refund currency must match the original payment.");
        if (amount.getAmount().signum() <= 0 || amount.getAmount().compareTo(record.getPaidAmount().getAmount()) > 0) throw new IllegalArgumentException("Refund amount must be positive and cannot exceed the payment.");
        PaymentResult result = processRefund(record.getOriginalGateway(), record.getTransactionId(), amount);
        if (result == null || !result.isSuccessful()) throw new IllegalStateException(result == null ? "Refund provider returned no result." : result.getMessage());
        return result;
    }

    private String keyFor(PaymentGateway gateway) {
        for (Map.Entry<String, PaymentGateway> entry : providers.entrySet()) {
            if (entry.getValue() == gateway) return entry.getKey();
        }
        if (gateway instanceof PayFastAdapter) return PayFastAdapter.KEY;
        if (gateway instanceof GlobalPayAdapter) return GlobalPayAdapter.KEY;
        return gateway.getClass().getSimpleName().toUpperCase(java.util.Locale.ROOT);
    }
}
