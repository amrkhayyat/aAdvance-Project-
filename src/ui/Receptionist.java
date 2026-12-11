
package ui;

import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CommandHistory;
import command.CommandResult;
import command.CreateBookingCommand;
import command.BookingCommandGateway;
import model.BookingBuilder;
import model.Room;

import java.util.Objects;

public class Receptionist {

    private final BookingCommandGateway bookingGateway;
    private final CommandHistory commandHistory;

    public Receptionist(
            BookingCommandGateway bookingGateway,
            CommandHistory commandHistory) {

        this.bookingGateway =
                Objects.requireNonNull(bookingGateway);

        this.commandHistory =
                Objects.requireNonNull(commandHistory);
    }

    public CommandResult createBooking(BookingBuilder builder) {
        return commandHistory.executeCommand(
                new CreateBookingCommand(bookingGateway, builder));
    }

    public Room findRoom(int roomNumber) {
        return bookingGateway.findRoom(roomNumber);
    }

    public CommandResult checkIn(String bookingId) {
        return commandHistory.executeCommand(
                new CheckInCommand(
                        bookingGateway, bookingId));
    }

    public CommandResult checkOut(String bookingId) {
        return commandHistory.executeCommand(
                new CheckOutCommand(
                        bookingGateway, bookingId));
    }

    public CommandResult cancelBooking(String bookingId) {
        return commandHistory.executeCommand(
                new CancelBookingCommand(
                        bookingGateway, bookingId));
    }

    public CommandResult undo() {
        return commandHistory.undo();
    }

    public CommandResult redo() {
        return commandHistory.redo();
    }
}
