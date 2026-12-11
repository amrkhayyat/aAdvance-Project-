package notification;

import model.Email;

import java.io.PrintStream;

public final class ConsoleEmailSender implements EmailSender {
    private final PrintStream output;

    public ConsoleEmailSender(PrintStream output) {
        this.output = output;
    }

    @Override
    public void send(Email to, String message) {
        output.println("[Email] " + to.getValue() + " | " + message);
    }
}
