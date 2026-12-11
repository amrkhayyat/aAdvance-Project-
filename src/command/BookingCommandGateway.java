
package command;

import model.Booking;
import model.BookingBuilder;
import model.Room;

public interface BookingCommandGateway {

    Booking createBooking(BookingBuilder builder);

    Room findRoom(int roomNumber);

    void undoCreateBooking(String bookingId);

    void recreateBooking(Booking booking);

    void checkIn(String bookingId);

    void undoCheckIn(String bookingId);

    void checkOut(String bookingId);

    void undoCheckOut(String bookingId);

    void cancelBooking(String bookingId);

    void undoCancelBooking(String bookingId);

    boolean isRefundIssued(String bookingId);
}
