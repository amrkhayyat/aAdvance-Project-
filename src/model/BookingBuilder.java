
package model;

import error.InvalidBookingException;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

public final class BookingBuilder {

    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private final Set<BookingExtra> extras =
            EnumSet.noneOf(BookingExtra.class);
    private String specialRequests;

    public BookingBuilder guest(Guest value) {
        guest = value;
        return this;
    }

    public BookingBuilder room(Room value) {
        room = value;
        return this;
    }

    public BookingBuilder stay(LocalDate in, LocalDate out) {
        checkIn = in;
        checkOut = out;
        return this;
    }

    public BookingBuilder addExtra(BookingExtra extra) {
        if (extra == null) {
            throw new InvalidBookingException("Choose a valid extra.");
        }

        extras.add(extra);
        return this;
    }

    public BookingBuilder specialRequests(String text) {
        specialRequests = text == null || text.isBlank()
                ? null
                : text.trim();

        return this;
    }

    public DateRange validate() {
        if (guest == null || room == null) {
            throw new InvalidBookingException(
                    "A guest and a room are required."
            );
        }

        return new DateRange(checkIn, checkOut);
    }

    public Booking build(int id, Money total) {
        DateRange dates = validate();

        if (id <= 0 || total == null
                || total.getAmount().signum() <= 0) {
            throw new InvalidBookingException(
                    "A booking needs a valid ID and a positive total."
            );
        }

        return new Booking(
                id,
                guest,
                room,
                dates,
                extras,
                specialRequests,
                total
        );
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public Set<BookingExtra> getExtras() {
        return Set.copyOf(extras);
    }
}
