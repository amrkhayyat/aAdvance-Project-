package notification;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryAuditLog implements AuditLog {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void record(String message) {
        entries.add(message);
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
