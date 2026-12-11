package error;

public class RoomFileException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public RoomFileException(String message) {
        super(message);
    }

    public RoomFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
