package state;

public final class CheckedInState extends AbstractBookingState {
    @Override
    public BookingState checkOut() { return new CheckedOutState(); }

    @Override
    public boolean occupiesDates() { return true; }

    @Override
    public boolean countsForRevenue() { return true; }

    @Override
    public String label() { return "CHECKED_IN"; }
}
