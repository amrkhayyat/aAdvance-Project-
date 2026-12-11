
package ui;

import command.BookingCommandGateway;
import command.CommandHistory;

import housekeeping.HousekeepingService;
import housekeeping.HousekeepingStaff;
import housekeeping.RoomAvailabilityUpdater;

import reports.ReportDataProvider;
import reports.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        RoomAvailabilityUpdater roomUpdater =
                roomNumber -> System.out.println(
                        "Room " + roomNumber + " marked AVAILABLE.");

        HousekeepingService housekeepingService =
                new HousekeepingService(roomUpdater);

        HousekeepingStaff staff =
                new HousekeepingStaff(
                        "S001",
                        "Housekeeping Staff");

        housekeepingService.addStaff(staff);

        BookingCommandGateway bookingGateway =
                new DemoBookingGateway();

        CommandHistory commandHistory =
                new CommandHistory(
                        message -> System.out.println(
                                "[AUDIT] " + message));

        Receptionist receptionist =
                new Receptionist(
                        bookingGateway,
                        commandHistory);

        HousekeepingUser housekeepingUser =
                new HousekeepingUser(
                        staff.getStaffId(),
                        housekeepingService);

        ReportDataProvider reportDataProvider =
                new DemoReportDataProvider();

        ReportService reportService =
                new ReportService(reportDataProvider);

        Manager manager =
                new Manager(reportService);

        ConsoleUI consoleUI =
                new ConsoleUI(
                        receptionist,
                        housekeepingUser,
                        manager,
                        commandHistory);

        consoleUI.start();
    }

    private static class DemoBookingGateway
            implements BookingCommandGateway {

        private enum BookingStatus {
            CREATED,
            CHECKED_IN,
            CHECKED_OUT,
            CANCELLED
        }

        private final Map<String, BookingStatus> bookings =
                new HashMap<>();

        private final Map<String, Boolean> refunds =
                new HashMap<>();

        @Override
        public void createBooking(String bookingId) {

            if (bookings.containsKey(bookingId)) {
                throw new IllegalStateException(
                        "Booking already exists.");
            }

            bookings.put(bookingId, BookingStatus.CREATED);
            refunds.put(bookingId, false);
        }

        @Override
        public void undoCreateBooking(String bookingId) {

            requireStatus(bookingId, BookingStatus.CREATED);

            if (isRefundIssued(bookingId)) {
                throw new IllegalStateException(
                        "Cannot remove a booking with a refund.");
            }

            bookings.remove(bookingId);
            refunds.remove(bookingId);
        }

        @Override
        public void checkIn(String bookingId) {
            requireStatus(bookingId, BookingStatus.CREATED);
            bookings.put(bookingId, BookingStatus.CHECKED_IN);
        }

        @Override
        public void undoCheckIn(String bookingId) {
            requireStatus(bookingId, BookingStatus.CHECKED_IN);
            bookings.put(bookingId, BookingStatus.CREATED);
        }

        @Override
        public void checkOut(String bookingId) {
            requireStatus(bookingId, BookingStatus.CHECKED_IN);
            bookings.put(bookingId, BookingStatus.CHECKED_OUT);
        }

        @Override
        public void undoCheckOut(String bookingId) {
            requireStatus(bookingId, BookingStatus.CHECKED_OUT);
            bookings.put(bookingId, BookingStatus.CHECKED_IN);
        }

        @Override
        public void cancelBooking(String bookingId) {

            BookingStatus status = getStatus(bookingId);

            if (status == BookingStatus.CHECKED_OUT
                    || status == BookingStatus.CANCELLED) {

                throw new IllegalStateException(
                        "This booking cannot be cancelled.");
            }

            bookings.put(bookingId, BookingStatus.CANCELLED);
        }

        @Override
        public void undoCancelBooking(String bookingId) {
            requireStatus(bookingId, BookingStatus.CANCELLED);
            bookings.put(bookingId, BookingStatus.CREATED);
        }

        @Override
        public boolean isRefundIssued(String bookingId) {
            return Boolean.TRUE.equals(refunds.get(bookingId));
        }

        private BookingStatus getStatus(String bookingId) {

            BookingStatus status = bookings.get(bookingId);

            if (status == null) {
                throw new IllegalArgumentException(
                        "Booking not found: " + bookingId);
            }

            return status;
        }

        private void requireStatus(
                String bookingId,
                BookingStatus expected) {

            BookingStatus actual = getStatus(bookingId);

            if (actual != expected) {
                throw new IllegalStateException(
                        "Expected " + expected
                        + " but booking status is " + actual);
            }
        }
    }

    private static class DemoReportDataProvider
            implements ReportDataProvider {

        @Override
        public int getTotalRooms() {
            return 20;
        }

        @Override
        public int countOccupiedRoomNights(
                LocalDate from,
                LocalDate to) {

            return 360;
        }

        @Override
        public BigDecimal getTotalPayments(
                LocalDate from,
                LocalDate to) {

            return new BigDecimal("5000.00");
        }

        @Override
        public BigDecimal getTotalRefunds(
                LocalDate from,
                LocalDate to) {

            return new BigDecimal("500.00");
        }
    }
}
