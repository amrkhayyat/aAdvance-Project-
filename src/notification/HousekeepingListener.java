package notification;

public final class HousekeepingListener implements BookingListener {
    private final CheckoutTaskHandler handler;

    public HousekeepingListener(CheckoutTaskHandler handler) {
        this.handler = handler;
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        handler.addForCheckout(event.bookingId(), event.room());
    }
}
