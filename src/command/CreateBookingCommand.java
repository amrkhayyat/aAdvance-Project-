package command;

import model.Booking;
import model.BookingBuilder;

import java.util.Objects;

/**
 * Creates a booking from validated domain input and supports undo/redo.
 * Booking details are supplied through BookingBuilder; an ID alone is not
 * sufficient information to create a booking.
 */
public final class CreateBookingCommand implements Command {
    private final BookingCommandGateway gateway;
    private final BookingBuilder builder;
    private Booking created;
    private boolean executed;

    public CreateBookingCommand(BookingCommandGateway gateway, BookingBuilder builder) {
        this.gateway = Objects.requireNonNull(gateway, "Booking gateway cannot be null.");
        this.builder = Objects.requireNonNull(builder, "Booking builder cannot be null.");
    }

    @Override
    public CommandResult execute() {
        if (executed) {
            return CommandResult.failure("Booking creation command was already executed.");
        }
        try {
            if (created == null) {
                created = gateway.createBooking(builder);
            } else {
                gateway.recreateBooking(created);
            }
            executed = true;
            return CommandResult.success("Booking created successfully: " + created.getId());
        } catch (RuntimeException exception) {
            return CommandResult.failure(message(exception));
        }
    }

    @Override
    public CommandResult undo() {
        if (!executed || created == null) {
            return CommandResult.failure("Booking was not created by this command.");
        }
        try {
            gateway.undoCreateBooking(String.valueOf(created.getId()));
            executed = false;
            return CommandResult.success("Booking creation undone.");
        } catch (RuntimeException exception) {
            return CommandResult.failure(message(exception));
        }
    }

    @Override
    public String getDescription() {
        return "Create booking " + (created == null ? "(new)" : created.getId());
    }

    public String describe() {
        return getDescription();
    }

    private String message(RuntimeException exception) {
        return exception.getMessage() == null
                ? exception.getClass().getSimpleName()
                : exception.getMessage();
    }
}
