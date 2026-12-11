package ui;

import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CommandHistory;
import command.CreateBookingCommand;
import error.InvalidBookingException;
import model.Booking;
import model.BookingBuilder;
import model.BookingExtra;
import model.Email;
import model.Guest;
import model.HousekeepingTask;
import model.MembershipLevel;
import model.Room;
import payment.PaymentService;
import pricing.PricingStrategy;
import pricing.PricingService;
import service.BookingService;
import service.HousekeepingService;
import service.MonthlyReport;
import service.ReportService;
import service.TextReportExporter;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Supplier;

public final class ConsoleMenu {
    private final BookingService bookingService;
    private final HousekeepingService housekeeping;
    private final ReportService reports;
    private final TextReportExporter exporter;
    private final PricingService pricing;
    private final PaymentService payments;
    private final CommandHistory history;
    private final AcceptanceScenarioRunner scenarios;
    private final Map<String, PricingStrategy> policies;
    private final Supplier<List<String>> auditEntries;
    private final Scanner input;
    private final PrintStream output;

    public ConsoleMenu(BookingService bookingService, HousekeepingService housekeeping,
                       ReportService reports, TextReportExporter exporter, PricingService pricing,
                       PaymentService payments, CommandHistory history, AcceptanceScenarioRunner scenarios,
                       Map<String, PricingStrategy> policies, Supplier<List<String>> auditEntries,
                       Scanner input, PrintStream output) {
        this.bookingService = bookingService;
        this.housekeeping = housekeeping;
        this.reports = reports;
        this.exporter = exporter;
        this.pricing = pricing;
        this.payments = payments;
        this.history = history;
        this.scenarios = scenarios;
        this.policies = Map.copyOf(policies);
        this.auditEntries = auditEntries;
        this.input = input;
        this.output = output;
    }

    public void run() {
        try {
            while (true) {
                output.println("\nHotelHub\n1. Receptionist\n2. Housekeeping\n3. Manager"
                    + "\n4. Run acceptance scenarios\n0. Exit");
                String choice = ask("Choice");
                if (choice.equals("0")) {
                    return;
                }
                execute(() -> {
                    switch (choice) {
                        case "1" -> receptionistMenu();
                        case "2" -> housekeepingMenu();
                        case "3" -> managerMenu();
                        case "4" -> scenarios.runAll();
                        default -> output.println("Unknown menu option.");
                    }
                });
            }
        } catch (NoSuchElementException exception) {
            output.println("End of input.");
        }
    }

    private void receptionistMenu() {
        while (true) {
            output.println("\nReceptionist\n1. List rooms\n2. List bookings\n3. Create booking"
                + "\n4. Pay\n5. Check in\n6. Check out\n7. Cancel\n8. Mark no-show"
                + "\n9. Undo\n10. Redo\n0. Back");
            String choice = ask("Choice");
            if (choice.equals("0")) {
                return;
            }
            execute(() -> {
                switch (choice) {
                    case "1" -> listRooms();
                    case "2" -> listBookings();
                    case "3" -> createBooking();
                    case "4" -> bookingService.pay(number("Booking ID"));
                    case "5" -> history.execute(new CheckInCommand(bookingService, String.valueOf(number("Booking ID"))));
                    case "6" -> history.execute(new CheckOutCommand(bookingService, String.valueOf(number("Booking ID"))));
                    case "7" -> history.execute(new CancelBookingCommand(bookingService, String.valueOf(number("Booking ID"))));
                    case "8" -> bookingService.markNoShow(number("Booking ID"));
                    case "9" -> history.undo();
                    case "10" -> history.redo();
                    default -> output.println("Unknown menu option.");
                }
            });
        }
    }

    private void housekeepingMenu() {
        while (true) {
            output.println("\nHousekeeping\n1. Open tasks\n2. Start task\n3. Complete task\n0. Back");
            String choice = ask("Choice");
            if (choice.equals("0")) {
                return;
            }
            execute(() -> {
                switch (choice) {
                    case "1" -> listTasks();
                    case "2" -> {
                        housekeeping.startTask(number("Task ID"), ask("Staff ID"));
                        output.println("Cleaning started.");
                    }
                    case "3" -> {
                        housekeeping.completeTask(number("Task ID"), ask("Staff ID"));
                        output.println("Task completed and room is available.");
                    }
                    default -> output.println("Unknown menu option.");
                }
            });
        }
    }

    private void managerMenu() {
        while (true) {
            output.println("\nManager\n1. Select pricing\n2. Select payment provider"
                + "\n3. Show monthly report\n4. Export monthly report\n5. Audit log\n0. Back");
            String choice = ask("Choice");
            if (choice.equals("0")) {
                return;
            }
            execute(() -> {
                switch (choice) {
                    case "1" -> selectPricing();
                    case "2" -> {
                        payments.selectProvider(ask("Provider (PAYFAST/GLOBALPAY)"));
                        output.println("Payment provider changed.");
                    }
                    case "3" -> output.print(exporter.format(monthlyReport()));
                    case "4" -> exportReport();
                    case "5" -> auditEntries.get().forEach(output::println);
                    default -> output.println("Unknown menu option.");
                }
            });
        }
    }

    private void createBooking() {
        Room room = bookingService.findRoom(number("Room number"));
        String name = ask("Guest name");
        Email email = new Email(ask("Email"));
        String phone = ask("Phone (optional)");
        MembershipLevel level = MembershipLevel.valueOf(
            ask("Membership (REGULAR/SILVER/GOLD)").toUpperCase(Locale.ROOT));
        Guest guest = new Guest(name, email, phone, level);
        LocalDate in = LocalDate.parse(ask("Check-in (YYYY-MM-DD)"));
        LocalDate out = LocalDate.parse(ask("Check-out (YYYY-MM-DD)"));
        BookingBuilder builder = new BookingBuilder().guest(guest).room(room).stay(in, out);

        String extras = ask("Extras (comma-separated EXTRA_BED, AIRPORT_PICKUP, LATE_CHECKOUT or blank)");
        if (!extras.isEmpty()) {
            for (String extra : extras.split(",")) {
                builder.addExtra(BookingExtra.valueOf(extra.trim().toUpperCase(Locale.ROOT)));
            }
        }
        builder.specialRequests(ask("Special requests (optional)"));
        CreateBookingCommand command = new CreateBookingCommand(bookingService, builder);
        history.execute(command);
        output.println(command.getDescription() + " completed.");
        listBookings();
    }

    private void listRooms() {
        for (Room room : bookingService.listRooms()) {
            output.printf("Room %d | %s | %s per night | %s once%n",
                room.getNumber(), room.getStatus(), room.nightlyRate(), room.oneTimeCharge());
        }
    }

    private void listBookings() {
        List<Booking> bookings = bookingService.listBookings();
        if (bookings.isEmpty()) {
            output.println("No bookings.");
        }
        for (Booking booking : bookings) {
            output.printf("%d | %s | room %d | %s to %s | %s | %s USD%n",
                booking.getId(), booking.getGuest().getName(), booking.getRoom().getNumber(),
                booking.getDates().checkIn(), booking.getDates().checkOut(),
                booking.getState().label(), booking.getTotal());
        }
    }

    private void listTasks() {
        List<HousekeepingTask> tasks = housekeeping.openTasks();
        if (tasks.isEmpty()) {
            output.println("No open cleaning tasks.");
        }
        for (HousekeepingTask task : tasks) {
            output.printf("Task %d | room %d | booking %d | %s | staff %s%n",
                task.getId(), task.getRoom().getNumber(), task.getBookingId(),
                task.getStatus(), task.getAssignedStaffId() == null ? "UNASSIGNED" : task.getAssignedStaffId());
        }
    }

    private void selectPricing() {
        PricingStrategy strategy = policies.get(ask("Policy (STANDARD/RAMADAN)").toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new InvalidBookingException("Unknown pricing policy.");
        }
        pricing.useStrategy(strategy);
        output.println("Pricing policy changed for new bookings.");
    }

    private MonthlyReport monthlyReport() {
        return reports.monthly(YearMonth.parse(ask("Month (YYYY-MM)")));
    }

    private void exportReport() {
        MonthlyReport report = monthlyReport();
        Path file = Path.of("report-" + report.month() + ".txt");
        try {
            exporter.export(report, file);
            output.println("Report saved to " + file);
        } catch (IOException exception) {
            output.println("Could not export report: " + exception.getMessage());
        }
    }

    private void execute(Runnable action) {
        try {
            action.run();
        } catch (NoSuchElementException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            output.println("Error: " + exception.getMessage());
        }
    }

    private int number(String label) {
        return Integer.parseInt(ask(label));
    }

    private String ask(String label) {
        output.print(label + ": ");
        return input.nextLine().trim();
    }
}
