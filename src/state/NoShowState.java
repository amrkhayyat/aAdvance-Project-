package state;

public final class NoShowState extends AbstractBookingState {
    @Override
    public boolean occupiesDates() { return false; }

    @Override
    public boolean countsForRevenue() { return false; }

    @Override
    public String label() { return "NO_SHOW"; }
}
