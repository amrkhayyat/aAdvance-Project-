package error;

public class UndoNotAllowedException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UndoNotAllowedException(String message) {
        super(message);
    }
}
