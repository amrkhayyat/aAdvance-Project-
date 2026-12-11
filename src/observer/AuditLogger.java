
package observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuditLogger implements BookingObserver {

    private final List<String> entries = new CopyOnWriteArrayList<>();

    @Override
    public void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(
                event,
                "Booking event cannot be null."
        );

        String entry = String.format(
                "[%s] BOOKING EVENT | Event ID: %s | Type: %s | Booking ID: %s | Room: %s | Guest: %s",
                event.getTimestamp(),
                event.getEventId(),
                event.getType(),
                event.getBookingId(),
                event.getRoomNumber(),
                event.getGuestName()
        );

        entries.add(entry);
    }

    public void logCommand(
            String action,
            String description,
            boolean success,
            String message
    ) {
        Objects.requireNonNull(action, "Action cannot be null.");
        Objects.requireNonNull(
                description,
                "Description cannot be null."
        );

        String result = success ? "SUCCESS" : "FAILURE";

        String entry = String.format(
                "[%s] %s | Command: %s | Result: %s | Message: %s",
                LocalDateTime.now(),
                action,
                description,
                result,
                message == null ? "" : message
        );

        entries.add(entry);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(
                new ArrayList<>(entries)
        );
    }

    public void printEntries() {
        List<String> snapshot = getEntries();

        if (snapshot.isEmpty()) {
            System.out.println("No audit entries available.");
            return;
        }

        for (String entry : snapshot) {
            System.out.println(entry);
        }
    }

    public int getEntryCount() {
        return entries.size();
    }

    public void clearEntries() {
        entries.clear();
    }
}
