
package housekeeping;

import java.util.Objects;

public class HousekeepingStaff {

    private final String staffId;
    private final String name;

    public HousekeepingStaff(String staffId, String name) {
        this.staffId = requireText(staffId, "Staff ID");
        this.name = requireText(name, "Staff name");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty.");
        }
        return value;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "HousekeepingStaff{" +
                "staffId='" + staffId + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || obj.getClass() != HousekeepingStaff.class) {
            return false;
        }

        HousekeepingStaff other = (HousekeepingStaff) obj;
        return staffId.equals(other.staffId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(staffId);
    }
}
