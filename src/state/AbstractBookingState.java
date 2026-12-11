package state;

import error.InvalidStateTransitionException;

public abstract class AbstractBookingState implements BookingState {
    @Override
    public BookingState pay() { throw rejected("pay"); }

    @Override
    public BookingState checkIn() { throw rejected("check in"); }

    @Override
    public BookingState checkOut() { throw rejected("check out"); }

    @Override
    public BookingState cancel() { throw rejected("cancel"); }

    @Override
    public BookingState markNoShow() { throw rejected("mark no-show"); }

    private InvalidStateTransitionException rejected(String action) {
        return new InvalidStateTransitionException("Cannot " + action + " while booking is " + label() + ".");
    }
}
