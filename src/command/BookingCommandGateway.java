
package command;

public interface BookingCommandGateway {

    void createBooking(String bookingId);

    void undoCreateBooking(String bookingId);

    void checkIn(String bookingId);

    void undoCheckIn(String bookingId);

    void checkOut(String bookingId);

    void undoCheckOut(String bookingId);

    void cancelBooking(String bookingId);

    void undoCancelBooking(String bookingId);

    boolean isRefundIssued(String bookingId);
}
