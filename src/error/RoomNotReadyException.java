package error;

public class RoomNotReadyException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public RoomNotReadyException(String message) {
        super(message);
    }
}
