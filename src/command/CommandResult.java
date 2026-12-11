
package command;

public final class CommandResult {

    private final boolean successful;
    private final String message;

    private CommandResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message == null ? "" : message;
    }

    public static CommandResult success(String message) {
        return new CommandResult(true, message);
    }

    public static CommandResult failure(String message) {
        return new CommandResult(false, message);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (successful ? "SUCCESS: " : "FAILED: ") + message;
    }
}
