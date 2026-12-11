package model;

import error.InvalidBookingException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Check-out must be after check-in.");
        }
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public long overlapNights(DateRange other) {
        LocalDate start = checkIn.isAfter(other.checkIn) ? checkIn : other.checkIn;
        LocalDate end = checkOut.isBefore(other.checkOut) ? checkOut : other.checkOut;
        return Math.max(0, ChronoUnit.DAYS.between(start, end));
    }
}
