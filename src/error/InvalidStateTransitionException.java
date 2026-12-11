package error;

public class InvalidStateTransitionException extends IllegalStateException {
    private static final long serialVersionUID = 1L;
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
