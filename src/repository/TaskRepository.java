package repository;

import model.HousekeepingTask;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Optional<HousekeepingTask> find(int id);
    void save(HousekeepingTask item);
    void delete(int id);
    List<HousekeepingTask> findAll();
    int nextId();
}
