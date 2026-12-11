
package command;

import java.util.Objects;

public class CancelBookingCommand implements Command {

    private final BookingCommandGateway gateway;
    private final String bookingId;

    private boolean executed;

    public CancelBookingCommand(BookingCommandGateway gateway, int bookingId) {
        this(gateway, String.valueOf(bookingId));
    }

    public CancelBookingCommand(
            BookingCommandGateway gateway,
            String bookingId) {

        this.gateway = Objects.requireNonNull(
                gateway, "Booking gateway cannot be null.");

        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking ID cannot be empty.");
        }

        this.bookingId = bookingId;
        this.executed = false;
    }

    @Override
    public CommandResult execute() {

        if (executed) {
            return CommandResult.failure(
                    "Cancellation command was already executed.");
        }

        try {
            gateway.cancelBooking(bookingId);
            executed = true;

            return CommandResult.success(
                    "Booking cancelled successfully: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public CommandResult undo() {

        if (!executed) {
            return CommandResult.failure(
                    "Cancellation was not executed.");
        }

        try {
            if (gateway.isRefundIssued(bookingId)) {
                return CommandResult.failure(
                        "Cannot undo cancellation because a paid refund was issued.");
            }

            gateway.undoCancelBooking(bookingId);
            executed = false;

            return CommandResult.success(
                    "Booking cancellation undone: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public String getDescription() {
        return "Cancel booking " + bookingId;
    }

    private String getErrorMessage(RuntimeException exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank()
                ? "An unexpected error occurred."
                : message;
    }
}
