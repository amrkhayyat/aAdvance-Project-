
package reports;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class ReportService {

    private final ReportDataProvider dataProvider;

    public ReportService(ReportDataProvider dataProvider) {
        this.dataProvider = Objects.requireNonNull(
                dataProvider,
                "Report data provider cannot be null.");
    }

    public ReportSnapshot generateReport(
            LocalDate from,
            LocalDate to) {

        validateDateRange(from, to);

        int totalRooms = dataProvider.getTotalRooms();

        if (totalRooms < 0) {
            throw new IllegalArgumentException(
                    "Total rooms cannot be negative.");
        }

        int occupiedRoomNights =
                dataProvider.countOccupiedRoomNights(from, to);

        if (occupiedRoomNights < 0) {
            throw new IllegalArgumentException(
                    "Occupied room nights cannot be negative.");
        }

        long numberOfNights =
                ChronoUnit.DAYS.between(from, to);

        long availableRoomNights =
                (long) totalRooms * numberOfNights;

        if (occupiedRoomNights > availableRoomNights) {
            throw new IllegalArgumentException(
                    "Occupied room nights exceed available room nights.");
        }

        BigDecimal totalPayments =
                dataProvider.getTotalPayments(from, to);

        BigDecimal totalRefunds =
                dataProvider.getTotalRefunds(from, to);

        validateMoney(totalPayments, "Total payments");
        validateMoney(totalRefunds, "Total refunds");

        double occupancyRate = 0.0;

        if (availableRoomNights > 0) {
            occupancyRate =
                    ((double) occupiedRoomNights
                    / availableRoomNights) * 100.0;
        }

        BigDecimal revenue =
                totalPayments.subtract(totalRefunds);

        return new ReportSnapshot(
                from,
                to,
                totalRooms,
                occupiedRoomNights,
                occupancyRate,
                totalPayments,
                totalRefunds,
                revenue
        );
    }

    public void printReport(ReportSnapshot report) {

        Objects.requireNonNull(report);

        System.out.println("\n================================");
        System.out.println("         HOTELHUB REPORT");
        System.out.println("================================");

        System.out.println(
                "Period: " + report.getFrom()
                + " to " + report.getTo());

        System.out.println(
                "Generated At: "
                + report.getGeneratedAt().format(
                        DateTimeFormatter.ofPattern(
                                "yyyy-MM-dd HH:mm:ss")));

        System.out.println("\n--- Occupancy Report ---");

        System.out.println(
                "Total Rooms: " + report.getTotalRooms());

        System.out.println(
                "Occupied Room Nights: "
                + report.getOccupiedRoomNights());

        System.out.printf(
                java.util.Locale.US,
                "Occupancy Rate: %.2f%%%n",
                report.getOccupancyRate());

        System.out.println("\n--- Financial Report ---");

        System.out.println(
                "Total Payments: "
                + report.getTotalPayments().toPlainString());

        System.out.println(
                "Total Refunds: "
                + report.getTotalRefunds().toPlainString());

        System.out.println(
                "Revenue: "
                + report.getRevenue().toPlainString());

        System.out.println("================================\n");
    }

    public void exportReport(
            ReportSnapshot report,
            Path filePath) throws IOException {

        Objects.requireNonNull(report);
        Objects.requireNonNull(filePath);

        Path absolutePath = filePath.toAbsolutePath();
        Path parent = absolutePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                absolutePath,
                StandardCharsets.UTF_8)) {

            writer.write("HOTELHUB REPORT");
            writer.newLine();

            writer.write(
                    "Period: " + report.getFrom()
                    + " to " + report.getTo());
            writer.newLine();

            writer.write(
                    "Generated At: " + report.getGeneratedAt());
            writer.newLine();

            writer.newLine();
            writer.write("OCCUPANCY REPORT");
            writer.newLine();

            writer.write(
                    "Total Rooms: " + report.getTotalRooms());
            writer.newLine();

            writer.write(
                    "Occupied Room Nights: "
                    + report.getOccupiedRoomNights());
            writer.newLine();

            writer.write(
                    "Occupancy Rate: "
                    + String.format(
                            java.util.Locale.US,
                            "%.2f%%",
                            report.getOccupancyRate()));
            writer.newLine();

            writer.newLine();
            writer.write("FINANCIAL REPORT");
            writer.newLine();

            writer.write(
                    "Total Payments: "
                    + report.getTotalPayments().toPlainString());
            writer.newLine();

            writer.write(
                    "Total Refunds: "
                    + report.getTotalRefunds().toPlainString());
            writer.newLine();

            writer.write(
                    "Revenue: "
                    + report.getRevenue().toPlainString());
            writer.newLine();
        }
    }

    private void validateDateRange(
            LocalDate from,
            LocalDate to) {

        Objects.requireNonNull(from, "Start date is required.");
        Objects.requireNonNull(to, "End date is required.");

        if (!to.isAfter(from)) {
            throw new IllegalArgumentException(
                    "End date must be after start date.");
        }
    }

    private void validateMoney(
            BigDecimal amount,
            String fieldName) {

        if (amount == null) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null.");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative.");
        }
    }
}
