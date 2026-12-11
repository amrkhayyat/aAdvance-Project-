
package command;

import java.util.Objects;

public class CreateBookingCommand implements Command {

    private final BookingCommandGateway gateway;
    private final String bookingId;

    private boolean executed;

    public CreateBookingCommand(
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
                    "Booking creation command was already executed.");
        }

        try {
            gateway.createBooking(bookingId);
            executed = true;

            return CommandResult.success(
                    "Booking created successfully: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public CommandResult undo() {

        if (!executed) {
            return CommandResult.failure(
                    "Booking was not created by this command.");
        }

        try {
            gateway.undoCreateBooking(bookingId);
            executed = false;

            return CommandResult.success(
                    "Booking creation undone: " + bookingId);

        } catch (RuntimeException exception) {
            return CommandResult.failure(
                    getErrorMessage(exception));
        }
    }

    @Override
    public String getDescription() {
        return "Create booking " + bookingId;
    }

    private String getErrorMessage(RuntimeException exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank()
                ? "An unexpected error occurred."
                : message;
    }
}
