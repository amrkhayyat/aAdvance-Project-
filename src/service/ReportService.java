package service;

import model.Booking;
import model.DateRange;
import model.Money;
import model.RefundRecord;
import repository.BookingRepository;
import repository.RefundRepository;
import repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Objects;

public final class ReportService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final RefundRepository refunds;

    public ReportService(BookingRepository bookings, RoomRepository rooms, RefundRepository refunds) {
        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
        this.refunds = Objects.requireNonNull(refunds);
    }

    public MonthlyReport monthly(YearMonth month) {
        Objects.requireNonNull(month, "Report month cannot be null.");
        DateRange period = new DateRange(month.atDay(1), month.plusMonths(1).atDay(1));
        long roomNights = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        Currency currency = Currency.getInstance("USD");
        for (Booking booking : bookings.findAll()) {
            if (booking.getState().occupiesDates()) roomNights += booking.getDates().overlapNights(period);
            if (booking.getState().countsForRevenue() && YearMonth.from(booking.getDates().checkIn()).equals(month)) {
                currency = booking.getTotal().getCurrency();
                revenue = revenue.add(booking.getTotal().getAmount());
            }
        }
        for (RefundRecord refund : refunds.findAll()) {
            if (YearMonth.from(refund.issuedOn()).equals(month)) {
                if (!currency.equals(refund.amount().getCurrency())) throw new IllegalStateException("Refund currency does not match report currency.");
                revenue = revenue.subtract(refund.amount().getAmount());
            }
        }
        long capacity = (long) rooms.findAll().size() * month.lengthOfMonth();
        BigDecimal occupancy = capacity == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(roomNights)
                .divide(BigDecimal.valueOf(capacity), 8, RoundingMode.HALF_UP);
        return new MonthlyReport(month, occupancy, Money.of(revenue, currency).round());
    }
}
