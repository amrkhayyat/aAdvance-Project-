
package housekeeping;

import java.time.LocalDateTime;
import java.util.Objects;

public class HousekeepingTask {

    private final String taskId;
    private final String sourceEventId;
    private final String bookingId;
    private final String roomNumber;
    private final LocalDateTime createdAt;

    private String assignedStaffId;
    private TaskStatus status;
    private LocalDateTime completedAt;

    public HousekeepingTask(
            String taskId,
            String sourceEventId,
            String bookingId,
            String roomNumber) {

        this.taskId = requireValue(taskId, "Task ID");
        this.sourceEventId = requireValue(sourceEventId, "Source event ID");
        this.bookingId = requireValue(bookingId, "Booking ID");
        this.roomNumber = requireValue(roomNumber, "Room number");

        this.createdAt = LocalDateTime.now();
        this.status = TaskStatus.PENDING;
    }

    public void assignTo(String staffId) {

        if (status != TaskStatus.PENDING
                && status != TaskStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only pending or assigned tasks can be reassigned.");
        }

        this.assignedStaffId = requireValue(staffId, "Staff ID");
        this.status = TaskStatus.ASSIGNED;
    }

    public void start() {

        if (status != TaskStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Only assigned tasks can be started.");
        }

        status = TaskStatus.IN_PROGRESS;
    }

    public void complete() {

        if (status != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only in-progress tasks can be completed.");
        }

        status = TaskStatus.COMPLETED;
        completedAt = LocalDateTime.now();
    }

    public void cancel() {

        if (status == TaskStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Completed tasks cannot be cancelled.");
        }

        if (status == TaskStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Task is already cancelled.");
        }

        status = TaskStatus.CANCELLED;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getSourceEventId() {
        return sourceEventId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getAssignedStaffId() {
        return assignedStaffId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    private String requireValue(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }

        return value;
    }
}
