package service;

import error.InvalidStateTransitionException;
import error.RoomNotFoundException;
import error.TaskNotFoundException;
import error.UndoNotAllowedException;
import housekeeping.HousekeepingStaff;
import model.HousekeepingTask;
import model.Room;
import notification.CheckoutTaskHandler;
import repository.RoomRepository;
import repository.TaskRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Single application service for task creation, assignment, cleaning and room release. */
public final class HousekeepingService implements CheckoutTaskHandler {
    private final TaskRepository tasks;
    private final RoomRepository rooms;
    private final Map<String, HousekeepingStaff> staff = new ConcurrentHashMap<>();

    public HousekeepingService(TaskRepository tasks, RoomRepository rooms) {
        this.tasks = Objects.requireNonNull(tasks, "Task repository is required.");
        this.rooms = Objects.requireNonNull(rooms, "Room repository is required.");
    }

    public void addStaff(HousekeepingStaff member) {
        Objects.requireNonNull(member, "Staff member cannot be null.");
        if (staff.putIfAbsent(member.getStaffId(), member) != null) {
            throw new IllegalArgumentException("Staff member already exists: " + member.getStaffId());
        }
    }

    @Override
    public synchronized void addForCheckout(int bookingId, Room room) {
        boolean exists = tasks.findAll().stream().anyMatch(t -> t.getBookingId() == bookingId && !t.isCompleted());
        if (exists) return;
        HousekeepingTask task = new HousekeepingTask(tasks.nextId(), bookingId, room);
        String leastBusy = staff.values().stream()
                .min(Comparator.comparingLong(member -> tasks.findAll().stream()
                        .filter(t -> member.getStaffId().equals(t.getAssignedStaffId()) && !t.isCompleted()).count()))
                .map(HousekeepingStaff::getStaffId).orElse(null);
        if (leastBusy != null) task.assignTo(leastBusy);
        tasks.save(task);
    }

    public List<HousekeepingTask> openTasks() {
        return tasks.findAll().stream().filter(task -> !task.isCompleted()).toList();
    }

    public List<HousekeepingTask> getTasksForStaff(String staffId) {
        requireStaff(staffId);
        return tasks.findAll().stream().filter(task -> staffId.equals(task.getAssignedStaffId())).toList();
    }

    public void assignTask(int taskId, String staffId) {
        requireStaff(staffId);
        HousekeepingTask task = findTask(taskId);
        task.assignTo(staffId);
        tasks.save(task);
    }

    public void startTask(int taskId, String staffId) {
        requireStaff(staffId);
        HousekeepingTask task = findTask(taskId);
        task.start(staffId);
        tasks.save(task);
    }

    public void completeTask(int taskId, String staffId) {
        requireStaff(staffId);
        HousekeepingTask task = findTask(taskId);
        if (task.getStatus() != HousekeepingTask.Status.IN_PROGRESS
                || !staffId.equals(task.getAssignedStaffId())) {
            throw new IllegalStateException("Task must be in progress and assigned to this staff member.");
        }
        makeRoomAvailable(task);
        task.complete(staffId);
        tasks.save(task);
    }

    public void markCleaned(int taskId) {
        HousekeepingTask task = findTask(taskId);
        if (task.isCompleted()) throw new InvalidStateTransitionException("Cleaning task " + taskId + " is already completed.");
        makeRoomAvailable(task);
        task.complete();
        tasks.save(task);
    }

    public void removeOpenTaskForBooking(int bookingId) {
        HousekeepingTask task = openTasks().stream().filter(item -> item.getBookingId() == bookingId)
                .findFirst().orElseThrow(() -> new UndoNotAllowedException("The cleaning task is no longer open."));
        tasks.delete(task.getId());
    }

    private HousekeepingTask findTask(int id) {
        return tasks.find(id).orElseThrow(() -> new TaskNotFoundException("Cleaning task " + id + " was not found."));
    }

    private void requireStaff(String staffId) {
        if (staffId == null || !staff.containsKey(staffId)) throw new IllegalArgumentException("Staff member does not exist.");
    }

    private void makeRoomAvailable(HousekeepingTask task) {
        int number = task.getRoom().getNumber();
        Room room = rooms.find(number).orElseThrow(() -> new RoomNotFoundException("Room " + number + " was not found."));
        room.markCleaned();
    }
}
