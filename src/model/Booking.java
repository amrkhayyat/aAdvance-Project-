package model;

import error.InvalidStateTransitionException;
import state.BookingState;
import state.PendingState;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Booking {
    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final Set<BookingExtra> extras;
    private final String specialRequests;
    private final Money total;
    private BookingState state;
    private PaymentReceipt payment;

    Booking(int id, Guest guest, Room room, DateRange dates, Set<BookingExtra> extras,
            String specialRequests, Money total) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extras = Set.copyOf(extras);
        this.specialRequests = specialRequests;
        this.total = total;
        state = new PendingState();
    }

    public int getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }
    public Set<BookingExtra> getExtras() { return extras; }
    public Optional<String> getSpecialRequests() { return Optional.ofNullable(specialRequests); }
    public Money getTotal() { return total; }
    public BookingState getState() { return state; }

    public void transitionTo(BookingState state) {
        this.state = Objects.requireNonNull(state);
    }

    public BookingSnapshot snapshot() {
        return new BookingSnapshot(id, state);
    }

    public void restore(BookingSnapshot snapshot) {
        if (snapshot.bookingId() != id) {
            throw new InvalidStateTransitionException("The snapshot belongs to a different booking.");
        }
        transitionTo(snapshot.state());
    }

    public Optional<PaymentReceipt> payment() {
        return Optional.ofNullable(payment);
    }

    public void recordPayment(PaymentReceipt receipt) {
        if (payment != null) {
            throw new InvalidStateTransitionException("This booking already has a payment.");
        }
        payment = Objects.requireNonNull(receipt);
    }
}
