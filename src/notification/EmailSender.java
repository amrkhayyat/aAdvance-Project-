package notification;

import model.Email;

public interface EmailSender {
    void send(Email to, String message);
}
