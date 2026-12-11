package notification;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class BookingEventPublisher {
    private final Map<BookingEventType, List<BookingListener>> listeners =
        new EnumMap<>(BookingEventType.class);

    public void subscribe(BookingEventType type, BookingListener listener) {
        listeners.computeIfAbsent(type, key -> new ArrayList<>()).add(listener);
    }

    public void publish(BookingEvent event) {
        for (BookingListener listener : List.copyOf(listeners.getOrDefault(event.type(), List.of()))) {
            listener.onBookingEvent(event);
        }
    }
}
