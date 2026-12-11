package notification;

public interface SmsSender {
    void send(String to, String message);
}
