package state;

public final class PendingState extends AbstractBookingState {
    @Override
    public BookingState pay() { return new ConfirmedState(); }

    @Override
    public BookingState cancel() { return new CancelledState(); }

    @Override
    public boolean canRemoveUnpaidBooking() { return true; }

    @Override
    public boolean occupiesDates() { return true; }

    @Override
    public boolean countsForRevenue() { return false; }

    @Override
    public String label() { return "PENDING"; }
}
