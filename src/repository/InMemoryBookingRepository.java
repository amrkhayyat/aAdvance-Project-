package repository;

import model.Booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Optional<Booking> find(int id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public void save(Booking item) {
        bookings.put(item.getId(), item);
    }

    @Override
    public void delete(int id) {
        bookings.remove(id);
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    @Override
    public int nextId() {
        return nextId++;
    }
}
