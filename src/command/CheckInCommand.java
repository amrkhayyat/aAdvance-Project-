
package command;

import java.util.Objects;

public class CheckInCommand implements Command {

    private final BookingCommandGateway gateway;
    private final String bookingId;

    private boolean executed;

    public CheckInCommand(BookingCommandGateway gateway, int bookingId) {
        this(gateway, String.valueOf(bookingId));
    }

    public CheckInCommand(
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
                    "Check-in command was already executed.");
        }

        try {
            gateway.checkIn(bookingId);
            executed = true;

            return CommandResult.success(
                    "Guest checked in: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public CommandResult undo() {

        if (!executed) {
            return CommandResult.failure(
                    "Check-in was not executed.");
        }

        try {
            gateway.undoCheckIn(bookingId);
            executed = false;

            return CommandResult.success(
                    "Check-in undone: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public String getDescription() {
        return "Check in booking " + bookingId;
    }

    private String getErrorMessage(RuntimeException exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank()
                ? "An unexpected error occurred."
                : message;
    }
}
