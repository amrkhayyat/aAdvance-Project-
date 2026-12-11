package state;

public final class CheckedOutState extends AbstractBookingState {
    @Override
    public boolean occupiesDates() { return true; }

    @Override
    public boolean countsForRevenue() { return true; }

    @Override
    public String label() { return "CHECKED_OUT"; }
}
