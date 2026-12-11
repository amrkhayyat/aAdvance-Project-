package notification;

public final class AuditListener implements BookingListener {
    private final AuditLog log;

    public AuditListener(AuditLog log) {
        this.log = log;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        log.record(event.occurredAt() + " | Booking " + event.bookingId() + ": " + event.type());
    }
}
