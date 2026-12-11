
package housekeeping;

import observer.BookingEvent;
import observer.BookingEventType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class HousekeepingService {

    private final Map<String, HousekeepingTask> tasks;
    private final Map<String, HousekeepingStaff> staffMembers;
    private final RoomAvailabilityUpdater roomUpdater;

    public HousekeepingService(RoomAvailabilityUpdater roomUpdater) {

        this.roomUpdater = Objects.requireNonNull(
                roomUpdater,
                "Room updater cannot be null."
        );

        this.tasks = new LinkedHashMap<>();
        this.staffMembers = new LinkedHashMap<>();
    }

    public synchronized void addStaff(HousekeepingStaff staff) {

        Objects.requireNonNull(staff, "Staff cannot be null.");

        if (staffMembers.containsKey(staff.getStaffId())) {
            throw new IllegalArgumentException(
                    "Staff member already exists."
            );
        }

        staffMembers.put(staff.getStaffId(), staff);
    }

    public synchronized HousekeepingTask createCleaningTask(
            BookingEvent event) {

        Objects.requireNonNull(event, "Booking event cannot be null.");

        if (event.getType() != BookingEventType.BOOKING_CHECKED_OUT) {
            throw new IllegalArgumentException(
                    "Cleaning tasks can only be created after checkout."
            );
        }

        // Prevent duplicate tasks for the same checkout event.
        for (HousekeepingTask existingTask : tasks.values()) {

            if (existingTask.getSourceEventId().equals(event.getEventId())) {
                return existingTask;
            }
        }

        String taskId = UUID.randomUUID().toString();

        HousekeepingTask task = new HousekeepingTask(
                taskId,
                event.getEventId(),
                event.getBookingId(),
                event.getRoomNumber()
        );

        tasks.put(taskId, task);

        // Assign the task to the least busy staff member.
        HousekeepingStaff availableStaff = findLeastBusyStaff();

        if (availableStaff != null) {
            task.assignTo(availableStaff.getStaffId());
        }

        return task;
    }

    public synchronized void assignTask(
            String taskId,
            String staffId) {

        HousekeepingTask task = findTask(taskId);

        if (staffId == null || !staffMembers.containsKey(staffId)) {
            throw new IllegalArgumentException(
                    "Staff member does not exist."
            );
        }

        task.assignTo(staffId);
    }

    public synchronized void startTask(
            String taskId,
            String staffId) {

        HousekeepingTask task = findTask(taskId);

        validateAssignedStaff(task, staffId);

        task.start();
    }

    public synchronized void completeTask(
            String taskId,
            String staffId) {

        HousekeepingTask task = findTask(taskId);

        validateAssignedStaff(task, staffId);

        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Task must be in progress before completion."
            );
        }

        // Update room availability before completing the task.
        roomUpdater.markRoomAvailable(task.getRoomNumber());

        task.complete();
    }

    public synchronized List<HousekeepingTask> getAllTasks() {

        return Collections.unmodifiableList(
                new ArrayList<>(tasks.values())
        );
    }

    public synchronized List<HousekeepingTask> getTasksForStaff(
            String staffId) {

        if (staffId == null || !staffMembers.containsKey(staffId)) {
            throw new IllegalArgumentException(
                    "Staff member does not exist."
            );
        }

        List<HousekeepingTask> result = new ArrayList<>();

        for (HousekeepingTask task : tasks.values()) {

            if (staffId.equals(task.getAssignedStaffId())) {
                result.add(task);
            }
        }

        return Collections.unmodifiableList(result);
    }

    public synchronized HousekeepingTask findTask(String taskId) {

        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException(
                    "Task ID cannot be empty."
            );
        }

        HousekeepingTask task = tasks.get(taskId);

        if (task == null) {
            throw new IllegalArgumentException(
                    "Housekeeping task not found: " + taskId
            );
        }

        return task;
    }

    public synchronized void cancelTasksForBooking(String bookingId) {

        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking ID cannot be empty."
            );
        }

        List<HousekeepingTask> bookingTasks = new ArrayList<>();

        // Validate all tasks before changing any of them.
        for (HousekeepingTask task : tasks.values()) {

            if (bookingId.equals(task.getBookingId())) {

                if (task.getStatus() == TaskStatus.COMPLETED) {
                    throw new IllegalStateException(
                            "Cannot cancel housekeeping tasks because a task is already completed."
                    );
                }

                bookingTasks.add(task);
            }
        }

        // Cancel tasks after successful validation.
        for (HousekeepingTask task : bookingTasks) {
            task.cancel();
        }
    }

    public synchronized void deleteTasksForBooking(String bookingId) {

        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking ID cannot be empty."
            );
        }

        // Validate all matching tasks before deleting any task.
        for (HousekeepingTask task : tasks.values()) {

            if (bookingId.equals(task.getBookingId())
                    && task.getStatus() == TaskStatus.COMPLETED) {

                throw new IllegalStateException(
                        "Cannot delete housekeeping tasks because a task is already completed."
                );
            }
        }

        // Delete all tasks belonging to this booking.
        tasks.entrySet().removeIf(
                entry -> bookingId.equals(
                        entry.getValue().getBookingId()
                )
        );
    }

    public synchronized int getTaskCount() {
        return tasks.size();
    }

    private HousekeepingStaff findLeastBusyStaff() {

        HousekeepingStaff selectedStaff = null;
        int minimumWorkload = Integer.MAX_VALUE;

        for (HousekeepingStaff staff : staffMembers.values()) {

            int workload = 0;

            for (HousekeepingTask task : tasks.values()) {

                if (staff.getStaffId().equals(
                        task.getAssignedStaffId())
                        && (task.getStatus() == TaskStatus.PENDING
                        || task.getStatus() == TaskStatus.ASSIGNED
                        || task.getStatus() == TaskStatus.IN_PROGRESS)) {

                    workload++;
                }
            }

            if (workload < minimumWorkload) {
                minimumWorkload = workload;
                selectedStaff = staff;
            }
        }

        return selectedStaff;
    }

    private void validateAssignedStaff(
            HousekeepingTask task,
            String staffId) {

        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException(
                    "Staff ID cannot be empty."
            );
        }

        if (!staffId.equals(task.getAssignedStaffId())) {
            throw new IllegalStateException(
                    "This task is not assigned to this staff member."
            );
        }
    }
}
