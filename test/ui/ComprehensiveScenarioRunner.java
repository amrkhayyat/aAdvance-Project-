package ui;

import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CreateBookingCommand;
import error.*;
import model.*;
import payment.GlobalPayAdapter;
import pricing.PricingStrategy;
import service.HousekeepingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;

/** Additional deterministic edge-case and negative-path integration tests. */
public final class ComprehensiveScenarioRunner {
    private static final LocalDate TODAY = LocalDate.of(2030, 3, 10);
    private int passed;
    private int failed;
    private final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        new ComprehensiveScenarioRunner().run();
    }

    private void run() {
        modelValidation();
        bookingValidation();
        paymentAndRefund();
        lifecycleAndAvailability();
        housekeepingWorkflow();
        commandHistory();
        noShowAndCancellation();
        reportsAndConsole();
        System.out.println("\nComprehensive scenarios: " + passed + " passed, " + failed + " failed.");
        failures.forEach(System.out::println);
        if (failed > 0) throw new AssertionError("Comprehensive scenarios failed: " + failed);
    }

    private void modelValidation() {
        test("D01 invalid date range rejected", () -> expect(InvalidBookingException.class,
                () -> new DateRange(TODAY, TODAY)));
        test("D02 reversed date range rejected", () -> expect(InvalidBookingException.class,
                () -> new DateRange(TODAY.plusDays(2), TODAY)));
        test("D03 null date rejected", () -> expect(InvalidBookingException.class,
                () -> new DateRange(null, TODAY.plusDays(1))));
        test("D04 invalid email rejected", () -> expect(InvalidEmailException.class,
                () -> new Email("user@")));
        test("D05 blank guest name rejected", () -> expect(IllegalArgumentException.class,
                () -> new Guest(" ", new Email("a@b.com"), null, MembershipLevel.REGULAR)));
        test("D06 null membership rejected", () -> expect(NullPointerException.class,
                () -> new Guest("A", new Email("a@b.com"), null, null)));
        test("D07 date ranges are half-open and adjacent", () -> {
            DateRange a = new DateRange(TODAY, TODAY.plusDays(2));
            DateRange b = new DateRange(TODAY.plusDays(2), TODAY.plusDays(4));
            check(!a.overlaps(b), "Adjacent stays must not overlap.");
        });
        test("D08 date overlap detected", () -> check(
                new DateRange(TODAY, TODAY.plusDays(3)).overlaps(
                        new DateRange(TODAY.plusDays(2), TODAY.plusDays(4))), "Expected overlap."));
    }

    private void bookingValidation() {
        test("B01 missing guest rejected", () -> expect(InvalidBookingException.class,
                () -> new BookingBuilder().room(Main.createSession(TODAY).bookings().findRoom(101))
                        .stay(TODAY, TODAY.plusDays(1)).validate()));
        test("B02 missing room rejected", () -> expect(InvalidBookingException.class,
                () -> new BookingBuilder().guest(guest(null)).stay(TODAY, TODAY.plusDays(1)).validate()));
        test("B03 unknown room rejected", () -> expect(RoomNotFoundException.class,
                () -> Main.createSession(TODAY).bookings().findRoom(999)));
        test("B04 invalid stay rejected", () -> expect(InvalidBookingException.class,
                () -> create(Main.createSession(TODAY), 101, TODAY, TODAY)));
        test("B05 unknown booking rejected", () -> expect(BookingNotFoundException.class,
                () -> Main.createSession(TODAY).bookings().find(999)));
        test("B06 duplicate overlapping booking rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            create(s, 101, TODAY, TODAY.plusDays(3));
            expect(RoomNotAvailableException.class,
                    () -> create(s, 101, TODAY.plusDays(1), TODAY.plusDays(2)));
        });
        test("B07 cancelled dates can be rebooked", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking first = create(s, 101, TODAY, TODAY.plusDays(2));
            s.bookings().cancel(first.getId());
            Booking second = create(s, 101, TODAY, TODAY.plusDays(2));
            check(second.getId() != first.getId(), "Expected a new booking ID.");
        });
        test("B08 extras are retained in booking", () -> {
            Main.Session s = Main.createSession(TODAY);
            BookingBuilder builder = new BookingBuilder().guest(guest(null)).room(s.bookings().findRoom(201))
                    .stay(TODAY, TODAY.plusDays(2)).addExtra(BookingExtra.EXTRA_BED)
                    .specialRequests("  quiet room  ");
            Booking b = s.bookings().create(builder);
            check(b.getExtras().contains(BookingExtra.EXTRA_BED), "Extra was not stored.");
            check(b.getSpecialRequests().orElse("").equals("quiet room"), "Request was not trimmed.");
        });
    }

    private void paymentAndRefund() {
        test("Y04 duplicate payment rejected without second charge", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            expect(InvalidStateTransitionException.class, () -> s.bookings().pay(b.getId()));
            check(b.payment().isPresent(), "Payment receipt missing.");
        });
        test("Y05 unknown provider rejected", () -> expect(IllegalArgumentException.class,
                () -> Main.createSession(TODAY).payments().selectProvider("NO_SUCH_PROVIDER")));
        test("Y06 empty provider rejected", () -> expect(IllegalArgumentException.class,
                () -> Main.createSession(TODAY).payments().selectProvider(" ")));
        test("Y07 provider decline keeps booking pending", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 301, TODAY, TODAY.plusDays(20));
            s.payments().selectProvider(GlobalPayAdapter.KEY);
            expect(PaymentDeclinedException.class, () -> s.bookings().pay(b.getId()));
            check(b.getState().label().equals("PENDING") && b.payment().isEmpty(), "Decline mutated booking.");
        });
        test("Y08 declined payment can retry with another provider", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 301, TODAY, TODAY.plusDays(20));
            s.payments().selectProvider(GlobalPayAdapter.KEY);
            expect(PaymentDeclinedException.class, () -> s.bookings().pay(b.getId()));
            s.payments().selectProvider("PAYFAST");
            s.bookings().pay(b.getId());
            check(b.getState().label().equals("CONFIRMED"), "Retry did not confirm booking.");
        });
        test("Y09 refund greater than payment rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            PaymentReceipt receipt = b.payment().orElseThrow();
            Money tooMuch = Money.of(receipt.total().getAmount().add(new BigDecimal("0.01")), receipt.total().getCurrency());
            expect(IllegalArgumentException.class, () -> s.payments().refund(receipt, tooMuch));
        });
        test("Y10 zero refund rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            expect(IllegalArgumentException.class, () -> s.payments().refund(b.payment().orElseThrow(),
                    Money.of(BigDecimal.ZERO, Currency.getInstance("USD"))));
        });
        test("Y11 refund currency mismatch rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            expect(IllegalArgumentException.class, () -> s.payments().refund(b.payment().orElseThrow(),
                    Money.of(new BigDecimal("1.00"), Currency.getInstance("EUR"))));
        });
    }

    private void lifecycleAndAvailability() {
        test("L09 check-in before arrival date rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY.plusDays(1), TODAY.plusDays(2));
            s.bookings().pay(b.getId());
            expect(InvalidStateTransitionException.class, () -> s.bookings().checkIn(b.getId()));
            check(b.getState().label().equals("CONFIRMED"), "Booking state changed.");
        });
        test("L10 check-in on arrival succeeds", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            s.bookings().checkIn(b.getId());
            check(b.getState().label().equals("CHECKED_IN") && b.getRoom().getStatus() == RoomStatus.OCCUPIED,
                    "Check-in did not update booking and room.");
        });
        test("L11 checkout before check-in rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            expect(InvalidStateTransitionException.class, () -> s.bookings().checkOut(b.getId()));
        });
        test("L12 check-in requires payment", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            expect(InvalidStateTransitionException.class, () -> s.bookings().checkIn(b.getId()));
        });
        test("L13 room cannot be checked in while dirty", () -> {
            Main.Session s = Main.createSession(TODAY);
            RoomStatusRoom.makeDirty(s.bookings().findRoom(101));
            Booking next = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(next.getId());
            expect(RoomNotReadyException.class, () -> s.bookings().checkIn(next.getId()));
        });
        test("L14 unconfigured extra rejected by pricing", () -> {
            var pricing = new pricing.PricingService(new pricing.StandardPricingStrategy(),
                    new pricing.BasePriceCalculator(), Map.of());
            expect(InvalidBookingException.class, () -> pricing.quote(guest(null),
                    Main.createSession(TODAY).bookings().findRoom(101),
                    new DateRange(TODAY, TODAY.plusDays(1)), java.util.Set.of(BookingExtra.EXTRA_BED)));
        });
    }

    private void housekeepingWorkflow() {
        test("H01 checkout creates assigned task", () -> {
            Main.Session s = checkedOutSession();
            HousekeepingTask task = s.housekeeping().openTasks().get(0);
            check(task.getAssignedStaffId() != null && task.getStatus() == HousekeepingTask.Status.ASSIGNED,
                    "Task was not automatically assigned.");
        });
        test("H02 unknown staff rejected", () -> {
            Main.Session s = checkedOutSession(); int id = s.housekeeping().openTasks().get(0).getId();
            expect(IllegalArgumentException.class, () -> s.housekeeping().startTask(id, "BAD-ID"));
        });
        test("H03 wrong staff cannot start task", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            expect(IllegalArgumentException.class, () -> s.housekeeping().startTask(t.getId(), "HK-02"));
        });
        test("H04 assigned staff starts task", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            s.housekeeping().startTask(t.getId(), t.getAssignedStaffId());
            check(t.getStatus() == HousekeepingTask.Status.IN_PROGRESS, "Task did not start.");
        });
        test("H05 task cannot complete before start", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            expect(IllegalStateException.class, () -> s.housekeeping().completeTask(t.getId(), t.getAssignedStaffId()));
        });
        test("H06 wrong staff cannot complete task", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            s.housekeeping().startTask(t.getId(), t.getAssignedStaffId());
            String wrong = t.getAssignedStaffId().equals("HK-01") ? "HK-02" : "HK-01";
            expect(IllegalStateException.class, () -> s.housekeeping().completeTask(t.getId(), wrong));
        });
        test("H07 complete task releases room", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            s.housekeeping().startTask(t.getId(), t.getAssignedStaffId());
            s.housekeeping().completeTask(t.getId(), t.getAssignedStaffId());
            check(t.isCompleted() && t.getRoom().getStatus() == RoomStatus.AVAILABLE, "Task/room not completed.");
        });
        test("H08 completed task cannot complete twice", () -> {
            Main.Session s = checkedOutSession(); HousekeepingTask t = s.housekeeping().openTasks().get(0);
            s.housekeeping().markCleaned(t.getId());
            expect(InvalidStateTransitionException.class, () -> s.housekeeping().markCleaned(t.getId()));
        });
        test("H09 missing task rejected", () -> expect(TaskNotFoundException.class,
                () -> Main.createSession(TODAY).housekeeping().markCleaned(999)));
    }

    private void commandHistory() {
        test("C01 undo empty history reports failure", () -> {
            var result = Main.createSession(TODAY).history().undo();
            check(!result.isSuccessful(), "Undo should fail with empty history.");
        });
        test("C02 redo empty history reports failure", () -> {
            var result = Main.createSession(TODAY).history().redo();
            check(!result.isSuccessful(), "Redo should fail with empty history.");
        });
        test("C03 create command execute undo redo", () -> {
            Main.Session s = Main.createSession(TODAY);
            BookingBuilder builder = builder(s, 101, TODAY, TODAY.plusDays(1));
            CreateBookingCommand cmd = new CreateBookingCommand(s.bookings(), builder);
            s.history().execute(cmd);
            int id = s.bookings().listBookings().get(0).getId();
            s.history().undo();
            check(s.bookings().listBookings().isEmpty(), "Undo did not remove booking.");
            s.history().redo();
            check(s.bookings().listBookings().size() == 1 && s.bookings().listBookings().get(0).getId() == id,
                    "Redo did not preserve the original booking ID.");
        });
        test("C04 invalid command execution does not enter history", () -> {
            Main.Session s = Main.createSession(TODAY);
            CreateBookingCommand cmd = new CreateBookingCommand(s.bookings(), builder(s, 302, TODAY, TODAY.plusDays(1)));
            var result = s.history().executeCommand(cmd);
            check(!result.isSuccessful() && !s.history().canUndo(), "Failed command entered history.");
        });
        test("C05 new command clears redo stack", () -> {
            Main.Session s = Main.createSession(TODAY);
            CreateBookingCommand first = new CreateBookingCommand(s.bookings(), builder(s, 101, TODAY, TODAY.plusDays(1)));
            s.history().execute(first); s.history().undo();
            CreateBookingCommand second = new CreateBookingCommand(s.bookings(), builder(s, 201, TODAY, TODAY.plusDays(1)));
            s.history().execute(second);
            check(!s.history().canRedo(), "Redo stack was not cleared.");
        });
    }

    private void noShowAndCancellation() {
        test("N01 no-show before arrival rejected", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY.plusDays(1), TODAY.plusDays(2)); s.bookings().pay(b.getId());
            expect(InvalidStateTransitionException.class, () -> s.bookings().markNoShow(b.getId()));
        });
        test("N02 no-show on arrival succeeds", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(1)); s.bookings().pay(b.getId());
            s.bookings().markNoShow(b.getId());
            check(b.getState().label().equals("NO_SHOW"), "No-show state missing.");
        });
        test("N03 unpaid booking cancellation no refund", () -> {
            Main.Session s = Main.createSession(TODAY); Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().cancel(b.getId());
            check(s.refunds().findByBookingId(b.getId()).isEmpty(), "Unexpected refund.");
        });
        test("N04 checked-in booking cannot be cancelled", () -> {
            Main.Session s = Main.createSession(TODAY); Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId()); s.bookings().checkIn(b.getId());
            expect(InvalidStateTransitionException.class, () -> s.bookings().cancel(b.getId()));
        });
        test("N05 unpaid pending booking can be removed", () -> {
            Main.Session s = Main.createSession(TODAY); Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().removeCreated(b.getId());
            check(s.bookings().listBookings().isEmpty(), "Booking was not removed.");
        });
        test("N06 paid booking cannot be removed", () -> {
            Main.Session s = Main.createSession(TODAY); Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
            s.bookings().pay(b.getId());
            expect(UndoNotAllowedException.class, () -> s.bookings().removeCreated(b.getId()));
        });
    }


    private void reportsAndConsole() {
        test("RPT01 pending booking excluded from revenue", () -> {
            Main.Session s = Main.createSession(TODAY);
            create(s, 101, TODAY, TODAY.plusDays(2));
            var report = new service.ReportService(s.bookingRepository(), s.roomRepository(), s.refunds())
                    .monthly(java.time.YearMonth.from(TODAY));
            check(report.revenue().getAmount().signum() == 0, "Pending booking counted as revenue.");
        });
        test("RPT02 confirmed booking included in revenue", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(2)); s.bookings().pay(b.getId());
            var report = new service.ReportService(s.bookingRepository(), s.roomRepository(), s.refunds())
                    .monthly(java.time.YearMonth.from(TODAY));
            check(report.revenue().equals(b.getTotal()), "Revenue does not match booking total.");
        });
        test("RPT03 cancelled booking excluded from revenue", () -> {
            Main.Session s = Main.createSession(TODAY);
            Booking b = create(s, 101, TODAY, TODAY.plusDays(2)); s.bookings().pay(b.getId());
            s.bookings().cancel(b.getId());
            var report = new service.ReportService(s.bookingRepository(), s.roomRepository(), s.refunds())
                    .monthly(java.time.YearMonth.from(TODAY));
            check(report.revenue().getAmount().signum() == 0, "Cancelled booking counted as revenue after refund.");
        });
        test("RPT04 report exporter formats occupancy and revenue", () -> {
            var report = new service.MonthlyReport(java.time.YearMonth.of(2030, 3),
                    new BigDecimal("0.125"), Money.of(new BigDecimal("123.45"), Currency.getInstance("USD")));
            String formatted = new service.TextReportExporter().format(report);
            check(formatted.contains("Occupancy: 12.50%") && formatted.contains("Revenue: 123.45 USD"),
                    "Report formatting is incorrect.");
        });
        test("UI01 invalid main menu option handled", () -> {
            String output = runConsole("9\n0\n");
            check(output.contains("Unknown menu option."), "Unknown option message missing.");
        });
        test("UI02 invalid receptionist option handled", () -> {
            String output = runConsole("1\n14\n0\n0\n");
            check(output.contains("Unknown menu option."), "Unknown receptionist option message missing.");
        });
        test("UI03 unknown booking payment handled", () -> {
            String output = runConsole("1\n4\n12\n0\n0\n");
            check(output.contains("Booking 12 was not found."), "Missing booking error not displayed.");
        });
        test("UI04 invalid numeric booking ID handled", () -> {
            String output = runConsole("1\n4\nabc\n0\n0\n");
            check(output.contains("Error: For input string"), "Invalid number was not handled.");
        });
        test("UI05 invalid email during booking does not crash menu", () -> {
            String output = runConsole("1\n3\n101\nTest User\nnot-an-email\n0\n0\n");
            check(output.contains("valid email") && output.contains("HotelHub"), "Invalid email did not return to menu.");
        });
        test("UI06 receptionist room listing output", () -> {
            String output = runConsole("1\n1\n0\n0\n");
            check(output.contains("Room 101") && output.contains("Room 302"), "Room list output incomplete.");
        });
        test("UI07 empty housekeeping queue output", () -> {
            String output = runConsole("2\n1\n0\n0\n");
            check(output.contains("No open cleaning tasks."), "Empty task queue message missing.");
        });
        test("UI08 manager unknown pricing policy handled", () -> {
            String output = runConsole("3\n1\nUNKNOWN\n0\n0\n");
            check(output.contains("Unknown pricing policy"), "Unknown policy error missing.");
        });
    }

    private String runConsole(String input) {
        Main.Session s = Main.createSession(TODAY);
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        java.io.PrintStream out = new java.io.PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8);
        ConsoleMenu menu = new ConsoleMenu(s.bookings(), s.housekeeping(),
                new service.ReportService(s.bookingRepository(), s.roomRepository(), s.refunds()),
                new service.TextReportExporter(), s.pricing(), s.payments(), s.history(),
                new AcceptanceScenarioRunner(Main::createSession, out), s.policies(), s.audit()::entries,
                new java.util.Scanner(input), out);
        menu.run();
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    private static final class RoomStatusRoom {
        private static void makeDirty(model.Room room) { room.occupy(); room.markDirty(); }
    }

    private Main.Session checkedOutSession() {
        Main.Session s = Main.createSession(TODAY);
        Booking b = create(s, 101, TODAY, TODAY.plusDays(1));
        s.bookings().pay(b.getId()); s.bookings().checkIn(b.getId()); s.bookings().checkOut(b.getId());
        return s;
    }

    private Booking create(Main.Session s, int room, LocalDate in, LocalDate out) {
        return s.bookings().create(builder(s, room, in, out));
    }

    private BookingBuilder builder(Main.Session s, int room, LocalDate in, LocalDate out) {
        return new BookingBuilder().guest(guest(null)).room(s.bookings().findRoom(room)).stay(in, out);
    }

    private Guest guest(String phone) {
        return new Guest("Test Guest", new Email("test@example.com"), phone, MembershipLevel.REGULAR);
    }

    private void test(String name, Runnable action) {
        try { action.run(); passed++; System.out.println("PASS | " + name); }
        catch (Throwable error) { failed++; failures.add("FAIL | " + name + " | " + error.getClass().getSimpleName() + ": " + error.getMessage()); }
    }

    private <T extends Throwable> T expect(Class<T> type, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (type.isInstance(error)) return type.cast(error);
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + error, error);
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but nothing was thrown.");
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
