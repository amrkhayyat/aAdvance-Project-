package model;

import java.time.LocalDate;

public record RefundRecord(int bookingId, Money amount, LocalDate issuedOn) {
}
