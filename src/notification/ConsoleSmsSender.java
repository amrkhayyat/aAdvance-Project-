package notification;

import java.io.PrintStream;

public final class ConsoleSmsSender implements SmsSender {
    private final PrintStream output;

    public ConsoleSmsSender(PrintStream output) {
        this.output = output;
    }

    @Override
    public void send(String to, String message) {
        output.println("[SMS] " + to + " | " + message);
    }
}
