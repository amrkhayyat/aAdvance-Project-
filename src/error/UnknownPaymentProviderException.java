package error;

public class UnknownPaymentProviderException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UnknownPaymentProviderException(String message) {
        super(message);
    }
}
