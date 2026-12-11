
package reports;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public final class ReportSnapshot {

    private final LocalDate from;
    private final LocalDate to;
    private final int totalRooms;
    private final int occupiedRoomNights;
    private final double occupancyRate;
    private final BigDecimal totalPayments;
    private final BigDecimal totalRefunds;
    private final BigDecimal revenue;
    private final LocalDateTime generatedAt;

    public ReportSnapshot(
            LocalDate from,
            LocalDate to,
            int totalRooms,
            int occupiedRoomNights,
            double occupancyRate,
            BigDecimal totalPayments,
            BigDecimal totalRefunds,
            BigDecimal revenue) {

        this.from = Objects.requireNonNull(from, "Start date cannot be null.");
        this.to = Objects.requireNonNull(to, "End date cannot be null.");

        if (!to.isAfter(from)) {
            throw new IllegalArgumentException(
                    "End date must be after start date."
            );
        }

        if (totalRooms < 0) {
            throw new IllegalArgumentException(
                    "Total rooms cannot be negative."
            );
        }

        if (occupiedRoomNights < 0) {
            throw new IllegalArgumentException(
                    "Occupied room nights cannot be negative."
            );
        }

        this.totalRooms = totalRooms;
        this.occupiedRoomNights = occupiedRoomNights;

        if (!Double.isFinite(occupancyRate)
                || occupancyRate < 0
                || occupancyRate > 100) {

            throw new IllegalArgumentException(
                    "Occupancy rate must be between 0 and 100."
            );
        }

        this.occupancyRate = occupancyRate;

        this.totalPayments = Objects.requireNonNull(
                totalPayments, "Total payments cannot be null."
        );

        this.totalRefunds = Objects.requireNonNull(
                totalRefunds, "Total refunds cannot be null."
        );

        this.revenue = Objects.requireNonNull(
                revenue, "Revenue cannot be null."
        );

        if (totalPayments.signum() < 0
                || totalRefunds.signum() < 0) {

            throw new IllegalArgumentException(
                    "Payments and refunds cannot be negative."
            );
        }

        if (revenue.compareTo(
                totalPayments.subtract(totalRefunds)) != 0) {

            throw new IllegalArgumentException(
                    "Revenue must equal total payments minus total refunds."
            );
        }

        this.generatedAt = LocalDateTime.now();
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public int getOccupiedRoomNights() {
        return occupiedRoomNights;
    }

    public double getOccupancyRate() {
        return occupancyRate;
    }

    public BigDecimal getTotalPayments() {
        return totalPayments;
    }

    public BigDecimal getTotalRefunds() {
        return totalRefunds;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
