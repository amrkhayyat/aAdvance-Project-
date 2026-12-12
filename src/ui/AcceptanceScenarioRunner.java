package ui;

import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CreateBookingCommand;
import error.InvalidEmailException;
import error.InvalidStateTransitionException;
import error.PaymentDeclinedException;
import error.RoomNotAvailableException;
import error.UndoNotAllowedException;
import model.Booking;
import model.BookingBuilder;
import model.BookingExtra;
import model.Email;
import model.Guest;
import model.HousekeepingTask;
import model.MembershipLevel;
import model.RefundRecord;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public final class AcceptanceScenarioRunner {
    private static final LocalDate MARCH_10 = LocalDate.of(2030, 3, 10);
    private static final LocalDate JULY_1 = LocalDate.of(2030, 7, 1);
    private static final LocalDate NOVEMBER_5 = LocalDate.of(2030, 11, 5);
    private final Function<LocalDate, Main.Session> sessions;
    private final PrintStream output;
    private int passed;
    private int total;

    public AcceptanceScenarioRunner(Function<LocalDate, Main.Session> sessions, PrintStream output) {
        this.sessions = Objects.requireNonNull(sessions, "Session factory is required.");
        this.output = Objects.requireNonNull(output, "Scenario output is required.");
    }

    public void runAll() {
        passed = 0;
        total = 0;
        output.println("\nHotelHub Appendix A");
        pricingCases();
        paymentCases();
        refundCases();
        lifecycleCases();
        undoCases();
        output.println("\nAcceptance result: " + passed + "/" + total + " passed.");
        if (passed != total) {
            throw new IllegalStateException("Some acceptance scenarios failed.");
        }
    }

    private void pricingCases() {
        check("P1", "174.00", () -> single(sessions.apply(MARCH_10), null).getTotal().toString());
        check("P2", "231.42", () -> silverDouble(sessions.apply(MARCH_10)).getTotal().toString());
        check("P3", "1702.56", () -> goldSuite(sessions.apply(MARCH_10)).getTotal().toString());
        check("P4", "266.22", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            session.pricing().useStrategy(session.policies().get("RAMADAN"));
            return create(session, 201, LocalDate.of(2030, 2, 15), 3,
                MembershipLevel.REGULAR, null).getTotal().toString();
        });
        check("P5", "231.42 before and after", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = silverDouble(session);
            String before = booking.getTotal().toString();
            session.pricing().useStrategy(session.policies().get("RAMADAN"));
            String after = booking.getTotal().toString();
            require(before.equals(after), "The existing price changed.");
            return after + " before and after";
        });
    }

    private void paymentCases() {
        check("Y1", "CONFIRMED via PAYFAST", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = single(session, null);
            session.bookings().pay(booking.getId());
            return status(booking) + " via " + booking.payment().orElseThrow().providerKey();
        });
        check("Y2", "Declined over limit; PENDING; 3784.50", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = longSuite(session);
            declineWithGlobalPay(session, booking);
            return "Declined over limit; " + status(booking) + "; " + booking.getTotal();
        });
        check("Y3", "CONFIRMED via PAYFAST", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = longSuite(session);
            declineWithGlobalPay(session, booking);
            session.payments().selectProvider("PAYFAST");
            session.bookings().pay(booking.getId());
            return status(booking) + " via " + booking.payment().orElseThrow().providerKey();
        });
    }

    private void refundCases() {
        check("R1", "174.00", () -> cancelSingle(MARCH_10.minusDays(9)));
        check("R2", "87.00", () -> cancelSingle(MARCH_10.minusDays(4)));
        check("R3", "0.00", () -> cancelSingle(MARCH_10.minusDays(1)));
        check("R4", "1702.56", () -> {
            Main.Session session = sessions.apply(JULY_1.minusDays(1));
            Booking booking = goldSuite(session);
            session.bookings().pay(booking.getId());
            session.bookings().cancel(booking.getId());
            return refunded(session, booking);
        });
        check("R5", "CANCELLED; no refund", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = single(session, null);
            session.bookings().cancel(booking.getId());
            require(session.refunds().findByBookingId(booking.getId()).isEmpty(), "Unpaid booking refunded.");
            return status(booking) + "; no refund";
        });
    }

    private void lifecycleCases() {
        check("L1", "Room not available", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            create(session, 201, MARCH_10, 3, MembershipLevel.REGULAR, null);
            RoomNotAvailableException error = rejected(RoomNotAvailableException.class,
                () -> create(session, 201, MARCH_10.plusDays(2), 2, MembershipLevel.REGULAR, null));
            require(error.getMessage().contains("already has a booking"), error.getMessage());
            return "Room not available";
        });
        check("L2", "Back-to-back booking accepted", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            create(session, 201, MARCH_10, 3, MembershipLevel.REGULAR, null);
            Booking next = create(session, 201, MARCH_10.plusDays(3), 2, MembershipLevel.REGULAR, null);
            require(next.getDates().checkIn().equals(MARCH_10.plusDays(3)), "Unexpected check-in date.");
            return "Back-to-back booking accepted";
        });
        check("L3", "Maintenance booking rejected", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            RoomNotAvailableException error = rejected(RoomNotAvailableException.class,
                () -> create(session, 302, MARCH_10, 3, MembershipLevel.REGULAR, null));
            require(error.getMessage().contains("302") && error.getMessage().contains("maintenance"),
                "Missing room number or maintenance reason.");
            return "Maintenance booking rejected";
        });
        check("L4", "Invalid state transition; PENDING", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = single(session, null);
            rejected(InvalidStateTransitionException.class, () -> session.bookings().checkIn(booking.getId()));
            return "Invalid state transition; " + status(booking);
        });
        check("L5", "CHECKED_OUT; DIRTY; task, notifications and audit recorded", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = fullStay(session);
            singleOpenTask(session, booking);
            for (String event : List.of("CREATED", "CONFIRMED", "CHECKED_IN", "CHECKED_OUT")) {
                String message = "Booking " + booking.getId() + ": " + event;
                String notices = session.messages().get();
                require(notices.lines().anyMatch(line -> line.startsWith("[Email]") && line.endsWith(message)),
                    "Missing email for " + event + ".");
                require(notices.lines().anyMatch(line -> line.startsWith("[SMS]") && line.endsWith(message)),
                    "Missing SMS for " + event + ".");
                require(session.audit().entries().stream().anyMatch(line -> line.endsWith(message)),
                    "Missing audit event " + event + ".");
            }
            return status(booking) + "; " + booking.getRoom().getStatus()
                + "; task, notifications and audit recorded";
        });
        check("L6", "AVAILABLE; task completed", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = fullStay(session);
            HousekeepingTask task = singleOpenTask(session, booking);
            session.housekeeping().markCleaned(task.getId());
            require(task.isCompleted() && session.housekeeping().openTasks().isEmpty(), "Task remains open.");
            return booking.getRoom().getStatus() + "; task completed";
        });
        check("L7", "Email sent; no SMS", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = single(session, null);
            session.bookings().pay(booking.getId());
            String notices = session.messages().get();
            require(notices.lines().anyMatch(line -> line.startsWith("[Email]") && line.endsWith("CONFIRMED")),
                "Missing confirmation email.");
            require(!notices.contains("[SMS]"), "SMS sent without a phone number.");
            return "Email sent; no SMS";
        });
        check("L8", "Invalid email rejected", () -> {
            rejected(InvalidEmailException.class, () -> new Email("ahmad.mail.com"));
            return "Invalid email rejected";
        });
    }

    private void undoCases() {
        check("U1", "CHECKED_IN; OCCUPIED; task removed", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = fullStay(session);
            session.history().undo();
            require(session.housekeeping().openTasks().isEmpty(), "An open cleaning task remains.");
            require(session.audit().entries().contains("Undo: CheckOut booking " + booking.getId()),
                "Missing undo audit entry.");
            return status(booking) + "; " + booking.getRoom().getStatus() + "; task removed";
        });
        check("U2", "CHECKED_OUT; DIRTY; task recreated", () -> {
            Main.Session session = sessions.apply(MARCH_10);
            Booking booking = fullStay(session);
            int originalTask = singleOpenTask(session, booking).getId();
            session.history().undo();
            session.history().redo();
            require(singleOpenTask(session, booking).getId() != originalTask, "No new task was created.");
            require(session.audit().entries().contains("Redo: CheckOut booking " + booking.getId()),
                "Missing redo audit entry.");
            return status(booking) + "; " + booking.getRoom().getStatus() + "; task recreated";
        });
        check("U3", "Cannot undo a paid refund; CANCELLED; 174.00", () -> {
            Main.Session session = sessions.apply(MARCH_10.minusDays(9));
            Booking booking = single(session, null);
            session.bookings().pay(booking.getId());
            session.history().execute(new CancelBookingCommand(session.bookings(), booking.getId()));
            UndoNotAllowedException error = rejected(UndoNotAllowedException.class, session.history()::undo);
            require(error.getMessage().contains("paid refund"), error.getMessage());
            return "Cannot undo a paid refund; " + status(booking) + "; " + refunded(session, booking);
        });
    }

    private Booking single(Main.Session session, String phone) {
        return create(session, 101, MARCH_10, 3, MembershipLevel.REGULAR, phone);
    }

    private Booking silverDouble(Main.Session session) {
        return create(session, 201, NOVEMBER_5, 2, MembershipLevel.SILVER, null, BookingExtra.EXTRA_BED);
    }

    private Booking goldSuite(Main.Session session) {
        return create(session, 301, JULY_1, 8, MembershipLevel.GOLD, null,
            BookingExtra.AIRPORT_PICKUP, BookingExtra.LATE_CHECKOUT);
    }

    private Booking longSuite(Main.Session session) {
        return create(session, 301, LocalDate.of(2030, 11, 1), 20, MembershipLevel.REGULAR, null);
    }

    private Booking create(Main.Session session, int number, LocalDate in, int nights,
                           MembershipLevel membership, String phone, BookingExtra... extras) {
        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), phone, membership);
        BookingBuilder builder = new BookingBuilder().guest(guest)
            .room(session.bookings().findRoom(number)).stay(in, in.plusDays(nights));
        for (BookingExtra extra : extras) {
            builder.addExtra(extra);
        }
        return session.bookings().create(builder);
    }

    private Booking fullStay(Main.Session session) {
        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), "0590000000", MembershipLevel.REGULAR);
        BookingBuilder builder = new BookingBuilder().guest(guest)
            .room(session.bookings().findRoom(101)).stay(MARCH_10, MARCH_10.plusDays(3));
        session.history().execute(new CreateBookingCommand(session.bookings(), builder));
        Booking booking = session.bookings().listBookings().get(0);
        session.bookings().pay(booking.getId());
        session.history().execute(new CheckInCommand(session.bookings(), booking.getId()));
        session.history().execute(new CheckOutCommand(session.bookings(), booking.getId()));
        return booking;
    }

    private HousekeepingTask singleOpenTask(Main.Session session, Booking booking) {
        List<HousekeepingTask> tasks = session.housekeeping().openTasks();
        require(tasks.size() == 1 && tasks.get(0).getBookingId() == booking.getId(), "Missing checkout task.");
        return tasks.get(0);
    }

    private void declineWithGlobalPay(Main.Session session, Booking booking) {
        session.payments().selectProvider("GLOBALPAY");
        PaymentDeclinedException error = rejected(PaymentDeclinedException.class,
            () -> session.bookings().pay(booking.getId()));
        require(error.getMessage().contains("over the transaction limit"), error.getMessage());
        require(booking.payment().isEmpty() && status(booking).equals("PENDING"),
            "A decline changed the booking state or recorded a receipt.");
    }

    private String cancelSingle(LocalDate day) {
        Main.Session session = sessions.apply(day);
        Booking booking = single(session, null);
        session.bookings().pay(booking.getId());
        session.payments().selectProvider("GLOBALPAY");
        session.bookings().cancel(booking.getId());
        return refunded(session, booking);
    }

    private String refunded(Main.Session session, Booking booking) {
        require(status(booking).equals("CANCELLED"), "Booking was not cancelled.");
        return session.refunds().findByBookingId(booking.getId())
            .map(RefundRecord::amount).map(Object::toString).orElse("0.00");
    }

    private String status(Booking booking) {
        return booking.getState().label();
    }

    private void check(String code, String expected, Supplier<String> scenario) {
        total++;
        String actual;
        try {
            actual = scenario.get();
        } catch (RuntimeException | AssertionError exception) {
            actual = exception.getClass().getSimpleName() + ": " + exception.getMessage();
        }
        boolean matches = expected.equals(actual);
        if (matches) {
            passed++;
        }
        output.println(code + " | expected: " + expected + " | actual: " + actual
            + " | " + (matches ? "PASS" : "FAIL"));
    }

    private <T extends RuntimeException> T rejected(Class<T> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (type.isInstance(exception)) {
                return type.cast(exception);
            }
            throw exception;
        }
        throw new AssertionError("Expected " + type.getSimpleName() + ".");
    }

    private void require(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
