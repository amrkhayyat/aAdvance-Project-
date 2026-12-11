
package observer;

import integration.SmsSender;

import java.util.Objects;

public class SMSNotifier implements BookingObserver {

    private static final String PHONE_PATTERN = "^\\+?[0-9]{8,15}$";

    private final SmsSender smsSender;

    public SMSNotifier(SmsSender smsSender) {
        this.smsSender = Objects.requireNonNull(
                smsSender,
                "SMS sender cannot be null"
        );
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Booking event cannot be null");

        String phone = event.getGuestPhone();

        if (phone == null || !phone.matches(PHONE_PATTERN)) {
            return;
        }

        String message = switch (event.getType()) {
            case BOOKING_CREATED ->
                    "Your HotelHub booking has been created.";
            case BOOKING_CHECKED_IN ->
                    "Your HotelHub check-in is complete.";
            case BOOKING_CHECKED_OUT ->
                    "Your HotelHub check-out is complete.";
            case BOOKING_CANCELLED ->
                    "Your HotelHub booking has been cancelled.";
        };

        smsSender.sendSms(phone, message);
    }
}
