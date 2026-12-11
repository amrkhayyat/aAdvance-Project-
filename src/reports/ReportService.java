package reports;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Report facade retained for the original Manager UI. */
public final class ReportService {
    private final ReportDataProvider provider;

    public ReportService(ReportDataProvider provider) {
        this.provider = Objects.requireNonNull(provider);
    }

    public ReportSnapshot generateReport(LocalDate from, LocalDate to) {
        if (from == null || to == null || !to.isAfter(from)) {
            throw new IllegalArgumentException("Report end date must be after start date.");
        }
        int rooms = provider.getTotalRooms();
        int occupied = provider.countOccupiedRoomNights(from, to);
        BigDecimal payments = provider.getTotalPayments(from, to);
        BigDecimal refunds = provider.getTotalRefunds(from, to);
        long capacity = (long) rooms * ChronoUnit.DAYS.between(from, to);
        double rate = capacity == 0 ? 0.0 : BigDecimal.valueOf(occupied)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP).doubleValue();
        return new ReportSnapshot(from, to, rooms, occupied, rate, payments, refunds, payments.subtract(refunds));
    }

    public void printReport(ReportSnapshot report) {
        System.out.println(format(report));
    }

    public void exportReport(ReportSnapshot report, Path path) throws IOException {
        Files.writeString(path, format(report));
    }

    private String format(ReportSnapshot r) {
        return "HotelHub report " + r.getFrom() + " to " + r.getTo() + System.lineSeparator()
                + "Rooms: " + r.getTotalRooms() + System.lineSeparator()
                + "Occupied room nights: " + r.getOccupiedRoomNights() + System.lineSeparator()
                + "Occupancy: " + String.format(java.util.Locale.ROOT, "%.2f%%", r.getOccupancyRate()) + System.lineSeparator()
                + "Payments: " + r.getTotalPayments() + System.lineSeparator()
                + "Refunds: " + r.getTotalRefunds() + System.lineSeparator()
                + "Revenue: " + r.getRevenue() + System.lineSeparator();
    }
}
