
package observer;

import housekeeping.HousekeepingService;

import java.util.Objects;

public class HousekeepingNotifier implements BookingObserver {

    private final HousekeepingService housekeepingService;

    public HousekeepingNotifier(
            HousekeepingService housekeepingService) {

        this.housekeepingService = Objects.requireNonNull(
                housekeepingService,
                "HousekeepingService cannot be null"
        );
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Booking event cannot be null");

        if (event.getType() != BookingEventType.BOOKING_CHECKED_OUT) {
            return;
        }

        housekeepingService.createCleaningTask(event);
    }
}
