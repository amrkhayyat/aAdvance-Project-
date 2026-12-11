package notification;

public final class SmsListener implements BookingListener {
    private final SmsSender sender;

    public SmsListener(SmsSender sender) {
        this.sender = sender;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        event.guest().getPhone().ifPresent(phone ->
            sender.send(phone, "Booking " + event.bookingId() + ": " + event.type()));
    }
}
