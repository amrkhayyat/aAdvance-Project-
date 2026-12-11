package repository;

import model.HousekeepingTask;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, HousekeepingTask> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Optional<HousekeepingTask> find(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public void save(HousekeepingTask item) {
        tasks.put(item.getId(), item);
    }

    @Override
    public void delete(int id) {
        tasks.remove(id);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public int nextId() {
        return nextId++;
    }
}
