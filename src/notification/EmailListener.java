package notification;

public final class EmailListener implements BookingListener {
    private final EmailSender sender;

    public EmailListener(EmailSender sender) {
        this.sender = sender;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        sender.send(event.guest().getEmail(), "Booking " + event.bookingId() + ": " + event.type());
    }
}
