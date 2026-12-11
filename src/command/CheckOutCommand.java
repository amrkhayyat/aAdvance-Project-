
package command;

import java.util.Objects;

public class CheckOutCommand implements Command {

    private final BookingCommandGateway gateway;
    private final String bookingId;

    private boolean executed;

    public CheckOutCommand(BookingCommandGateway gateway, int bookingId) {
        this(gateway, String.valueOf(bookingId));
    }

    public CheckOutCommand(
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
                    "Check-out command was already executed.");
        }

        try {
            gateway.checkOut(bookingId);
            executed = true;

            return CommandResult.success(
                    "Guest checked out successfully: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public CommandResult undo() {

        if (!executed) {
            return CommandResult.failure(
                    "Check-out was not executed.");
        }

        try {
            gateway.undoCheckOut(bookingId);
            executed = false;

            return CommandResult.success(
                    "Check-out undone: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public String getDescription() {
        return "Check out booking " + bookingId;
    }

    private String getErrorMessage(RuntimeException exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank()
                ? "An unexpected error occurred."
                : message;
    }
}
