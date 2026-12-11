package model;

import error.InvalidEmailException;

import java.util.regex.Pattern;

public final class Email {
    private static final Pattern FORMAT = Pattern.compile(
        "[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@"
        + "[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
        + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+"
    );

    private final String value;

    public Email(String value) {
        if (value == null || !FORMAT.matcher(value.trim()).matches()) {
            throw new InvalidEmailException("Enter a valid email address.");
        }
        this.value = value.trim();
    }

    public String getValue() {
        return value;
    }
}
