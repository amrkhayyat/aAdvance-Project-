
package observer;

import model.Booking;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public final class BookingEvent {

    private final String eventId;
    private final BookingEventType type;
    private final String bookingId;
    private final String roomNumber;
    private final String guestName;
    private final String guestEmail;
    private final String guestPhone;
    private final LocalDateTime timestamp;

    public BookingEvent(BookingEventType type, BookingEventData data) {
        this(UUID.randomUUID().toString(), type, data, LocalDateTime.now());
    }

    public BookingEvent(
            String eventId,
            BookingEventType type,
            BookingEventData data,
            LocalDateTime timestamp
    ) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID cannot be empty.");
        }

        this.eventId = eventId;
        this.type = Objects.requireNonNull(
                type, "Event type cannot be null."
        );

        Objects.requireNonNull(data, "Event data cannot be null.");

        this.bookingId = data.getBookingId();
        this.roomNumber = data.getRoomNumber();
        this.guestName = data.getGuestName();
        this.guestEmail = data.getGuestEmail();
        this.guestPhone = data.getGuestPhone();

        this.timestamp = Objects.requireNonNull(
                timestamp, "Timestamp cannot be null."
        );
    }

    public BookingEvent(BookingEventType type, Booking booking) {
        this(type, createEventData(booking));
    }

    private static BookingEventData createEventData(Booking booking) {
        Objects.requireNonNull(booking, "Booking cannot be null.");

        return new BookingEventData(
                booking.getBookingId(),
                booking.getRoomNumber(),
                booking.getGuestName(),
                booking.getGuestEmail(),
                booking.getGuestPhone()
        );
    }

    public String getEventId() {
        return eventId;
    }

    public BookingEventType getType() {
        return type;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "BookingEvent{" +
                "eventId='" + eventId + '\'' +
                ", type=" + type +
                ", bookingId='" + bookingId + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", guestName='" + guestName + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
