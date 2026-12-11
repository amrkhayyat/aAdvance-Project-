package model;

import error.InvalidStateTransitionException;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Room {
    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException("A room number must be positive.");
        }
        this.number = number;
        this.status = Objects.requireNonNull(status, "A room status is required.");
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public abstract BigDecimal nightlyRate();

    public abstract BigDecimal oneTimeCharge();

    public boolean allowsNewBooking() {
        return status != RoomStatus.MAINTENANCE;
    }

    public boolean isReadyForCheckIn() {
        return status == RoomStatus.AVAILABLE;
    }

    public void occupy() {
        changeStatus(RoomStatus.AVAILABLE, RoomStatus.OCCUPIED);
    }

    public void markDirty() {
        changeStatus(RoomStatus.OCCUPIED, RoomStatus.DIRTY);
    }

    public void markCleaned() {
        changeStatus(RoomStatus.DIRTY, RoomStatus.AVAILABLE);
    }

    public void restoreOccupiedAfterCheckout() {
        changeStatus(RoomStatus.DIRTY, RoomStatus.OCCUPIED);
    }

    public void restoreAvailableAfterCheckIn() {
        changeStatus(RoomStatus.OCCUPIED, RoomStatus.AVAILABLE);
    }

    private void changeStatus(RoomStatus expected, RoomStatus next) {
        if (status != expected) {
            throw new InvalidStateTransitionException(
                "Room " + number + " is " + status + ". Expected " + expected + "."
            );
        }
        status = next;
    }
}
