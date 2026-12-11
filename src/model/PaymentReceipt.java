package model;

public record PaymentReceipt(String providerKey, String transactionId, Money total) {
}
