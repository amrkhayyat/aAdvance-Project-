
package observer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class BookingEventPublisher {

    private final List<BookingObserver> observers =
            new CopyOnWriteArrayList<>();

    public void registerObserver(BookingObserver observer) {
        Objects.requireNonNull(observer, "Observer cannot be null");

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(BookingObserver observer) {
        observers.remove(observer);
    }

    public void publish(BookingEvent event) {
        Objects.requireNonNull(event, "Event cannot be null");

        for (BookingObserver observer : observers) {
            try {
                observer.onBookingEvent(event);
            } catch (RuntimeException e) {
                System.err.println(
                        "Error notifying observer: " + e.getMessage()
                );
            }
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
