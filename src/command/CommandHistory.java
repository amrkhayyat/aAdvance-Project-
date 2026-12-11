
package command;

import observer.AuditLogger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Consumer;

public class CommandHistory {

    private final Deque<Command> undoStack;
    private final Deque<Command> redoStack;

    private final AuditLogger auditLogger;
    private final Consumer<String> legacyLogger;

    // Constructor used by the real application.
    public CommandHistory(AuditLogger auditLogger) {
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
        this.auditLogger = Objects.requireNonNull(
                auditLogger,
                "AuditLogger cannot be null."
        );
        this.legacyLogger = null;
    }

    // Kept temporarily for compatibility with the existing Main.
    public CommandHistory(Consumer<String> logger) {
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
        this.auditLogger = null;
        this.legacyLogger = Objects.requireNonNull(
                logger,
                "Logger cannot be null."
        );
    }

    public CommandHistory() {
        this(System.out::println);
    }

    public synchronized CommandResult executeCommand(
            Command command) {

        Objects.requireNonNull(command, "Command cannot be null.");

        CommandResult result;

        try {
            result = command.execute();
        } catch (RuntimeException exception) {
            result = CommandResult.failure(
                    "Execute failed: " + exception.getMessage()
            );
        }

        if (result.isSuccessful()) {
            undoStack.push(command);
            redoStack.clear();
        }

        log("EXECUTE", command.getDescription(), result);

        return result;
    }

    public synchronized CommandResult undo() {

        if (undoStack.isEmpty()) {
            CommandResult result = CommandResult.failure(
                    "There are no commands to undo."
            );

            log("UNDO", "No available command", result);
            return result;
        }

        Command command = undoStack.peek();

        CommandResult result;

        try {
            result = command.undo();
        } catch (RuntimeException exception) {
            result = CommandResult.failure(
                    "Undo failed: " + exception.getMessage()
            );
        }

        // Remove the command whether Undo succeeds or fails.
        undoStack.pop();

        if (result.isSuccessful()) {
            redoStack.push(command);
        }

        log("UNDO", command.getDescription(), result);

        return result;
    }

    public synchronized CommandResult redo() {

        if (redoStack.isEmpty()) {
            CommandResult result = CommandResult.failure(
                    "There are no commands to redo."
            );

            log("REDO", "No available command", result);
            return result;
        }

        Command command = redoStack.peek();

        CommandResult result;

        try {
            result = command.execute();
        } catch (RuntimeException exception) {
            result = CommandResult.failure(
                    "Redo failed: " + exception.getMessage()
            );
        }

        if (result.isSuccessful()) {
            redoStack.pop();
            undoStack.push(command);
        }

        log("REDO", command.getDescription(), result);

        return result;
    }

    public synchronized void undo(int numberOfCommands) {

        validateCount(numberOfCommands);

        for (int i = 0; i < numberOfCommands; i++) {
            CommandResult result = undo();

            if (!result.isSuccessful()) {
                break;
            }
        }
    }

    public synchronized void redo(int numberOfCommands) {

        validateCount(numberOfCommands);

        for (int i = 0; i < numberOfCommands; i++) {
            CommandResult result = redo();

            if (!result.isSuccessful()) {
                break;
            }
        }
    }

    public synchronized boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public synchronized boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public synchronized int getUndoCount() {
        return undoStack.size();
    }

    public synchronized int getRedoCount() {
        return redoStack.size();
    }

    public synchronized void clearHistory() {
        undoStack.clear();
        redoStack.clear();

        log(
                "CLEAR HISTORY",
                "Command history cleared",
                CommandResult.success(
                        "Undo and Redo history cleared."
                )
        );
    }

    private void validateCount(int count) {

        if (count < 0) {
            throw new IllegalArgumentException(
                    "Number of commands cannot be negative."
            );
        }
    }

    private void log(
            String action,
            String description,
            CommandResult result) {

        if (auditLogger != null) {
            auditLogger.logCommand(
                    action,
                    description,
                    result.isSuccessful(),
                    result.getMessage()
            );
        } else {
            legacyLogger.accept(
                    action + " | " + description
                    + " | "
                    + (result.isSuccessful() ? "SUCCESS" : "FAILURE")
                    + " | " + result.getMessage()
            );
        }
    }
}
