
package observer;

import integration.EmailSender;

import java.util.Objects;

public class EmailNotifier implements BookingObserver {

    private final EmailSender emailSender;

    public EmailNotifier(EmailSender emailSender) {
        this.emailSender = Objects.requireNonNull(
                emailSender,
                "Email sender cannot be null"
        );
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Booking event cannot be null");

        String email = event.getGuestEmail();

        if (email == null || email.isBlank()) {
            return;
        }

        String subject = "HotelHub Booking Notification";

        String message = switch (event.getType()) {
            case BOOKING_CREATED ->
                    "Your booking has been created successfully.";
            case BOOKING_CHECKED_IN ->
                    "Your check-in has been completed successfully.";
            case BOOKING_CHECKED_OUT ->
                    "Your check-out has been completed successfully.";
            case BOOKING_CANCELLED ->
                    "Your booking has been cancelled.";
        };

        emailSender.sendEmail(email, subject, message);
    }
}
