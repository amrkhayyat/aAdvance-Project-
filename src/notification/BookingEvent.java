package notification;

import model.Guest;
import model.Room;

import java.time.Instant;

public record BookingEvent(int bookingId, Guest guest, Room room,
                           BookingEventType type, Instant occurredAt) {
}
