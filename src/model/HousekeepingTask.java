package model;

import java.util.Objects;

public final class HousekeepingTask {
    public enum Status { PENDING, ASSIGNED, IN_PROGRESS, COMPLETED }

    private final int id;
    private final int bookingId;
    private final Room room;
    private boolean completed;
    private String assignedStaffId;
    private Status status = Status.PENDING;

    public HousekeepingTask(int id, int bookingId, Room room) {
        if (id <= 0 || bookingId <= 0) throw new IllegalArgumentException("Task and booking IDs must be positive.");
        this.id = id;
        this.bookingId = bookingId;
        this.room = Objects.requireNonNull(room, "Room cannot be null.");
    }

    public int getId() { return id; }
    public int getBookingId() { return bookingId; }
    public Room getRoom() { return room; }
    public boolean isCompleted() { return completed; }
    public String getAssignedStaffId() { return assignedStaffId; }
    public Status getStatus() { return status; }

    public void assignTo(String staffId) {
        if (completed || status == Status.IN_PROGRESS) throw new IllegalStateException("Task cannot be reassigned now.");
        if (staffId == null || staffId.isBlank()) throw new IllegalArgumentException("Staff ID is required.");
        assignedStaffId = staffId;
        status = Status.ASSIGNED;
    }

    public void start(String staffId) {
        requireAssignedStaff(staffId);
        if (status != Status.ASSIGNED) throw new IllegalStateException("Task must be assigned before it starts.");
        status = Status.IN_PROGRESS;
    }

    public void complete(String staffId) {
        requireAssignedStaff(staffId);
        if (status != Status.IN_PROGRESS) throw new IllegalStateException("Task must be in progress before completion.");
        completed = true;
        status = Status.COMPLETED;
    }

    public void complete() {
        if (completed) throw new IllegalStateException("Task is already completed.");
        completed = true;
        status = Status.COMPLETED;
    }

    private void requireAssignedStaff(String staffId) {
        if (assignedStaffId == null || !assignedStaffId.equals(staffId)) {
            throw new IllegalArgumentException("Task is not assigned to this staff member.");
        }
    }

    @Override public String toString() {
        return "Task " + id + " | room " + room.getNumber() + " | booking " + bookingId
                + " | " + status + (assignedStaffId == null ? "" : " | staff " + assignedStaffId);
    }
}
