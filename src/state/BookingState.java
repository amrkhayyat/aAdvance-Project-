package state;

public interface BookingState {
    BookingState pay();
    BookingState checkIn();
    BookingState checkOut();
    BookingState cancel();
    BookingState markNoShow();
    boolean occupiesDates();
    boolean countsForRevenue();
    String label();

    default boolean canRemoveUnpaidBooking() {
        return false;
    }
}
