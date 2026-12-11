package ui;

import model.HousekeepingTask;
import service.HousekeepingService;

import java.util.List;
import java.util.Objects;

public final class HousekeepingUser {
    private final String staffId;
    private final HousekeepingService housekeepingService;

    public HousekeepingUser(String staffId, HousekeepingService housekeepingService) {
        if (staffId == null || staffId.isBlank()) throw new IllegalArgumentException("Staff ID is required.");
        this.staffId = staffId;
        this.housekeepingService = Objects.requireNonNull(housekeepingService, "Housekeeping service cannot be null.");
    }

    public List<HousekeepingTask> viewMyTasks() { return housekeepingService.getTasksForStaff(staffId); }
    public void startCleaning(int taskId) { housekeepingService.startTask(taskId, staffId); }
    public void completeCleaning(int taskId) { housekeepingService.completeTask(taskId, staffId); }
    public String getStaffId() { return staffId; }
}
