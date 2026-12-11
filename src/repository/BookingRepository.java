package repository;

import model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Optional<Booking> find(int id);
    void save(Booking item);
    void delete(int id);
    List<Booking> findAll();
    int nextId();
}
