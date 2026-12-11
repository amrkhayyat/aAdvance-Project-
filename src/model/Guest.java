package model;

import java.util.Objects;
import java.util.Optional;

public final class Guest {
    private final String name;
    private final Email email;
    private final String phone;
    private final MembershipLevel membership;

    public Guest(String name, Email email, String phone, MembershipLevel membership) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A guest name is required.");
        }
        this.name = name.trim();
        this.email = Objects.requireNonNull(email, "A guest email is required.");
        this.phone = phone == null || phone.isBlank() ? null : phone.trim();
        this.membership = Objects.requireNonNull(membership, "A membership level is required.");
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Optional<String> getPhone() {
        return Optional.ofNullable(phone);
    }

    public MembershipLevel getMembership() {
        return membership;
    }
}
