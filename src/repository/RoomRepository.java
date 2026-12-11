package repository;

import model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> find(int number);
    void save(Room room);
    List<Room> findAll();
}
