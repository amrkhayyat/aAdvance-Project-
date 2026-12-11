package state;

public final class CancelledState extends AbstractBookingState {
    @Override
    public boolean occupiesDates() { return false; }

    @Override
    public boolean countsForRevenue() { return false; }

    @Override
    public String label() { return "CANCELLED"; }
}
