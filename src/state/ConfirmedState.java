package state;

public final class ConfirmedState extends AbstractBookingState {
    @Override
    public BookingState checkIn() { return new CheckedInState(); }

    @Override
    public BookingState cancel() { return new CancelledState(); }

    @Override
    public BookingState markNoShow() { return new NoShowState(); }

    @Override
    public boolean occupiesDates() { return true; }

    @Override
    public boolean countsForRevenue() { return true; }

    @Override
    public String label() { return "CONFIRMED"; }
}
