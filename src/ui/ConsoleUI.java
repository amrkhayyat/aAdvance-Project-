
package ui;

import command.CommandHistory;
import command.CommandResult;
import model.HousekeepingTask;
import model.BookingBuilder;
import model.BookingExtra;
import model.Email;
import model.Guest;
import model.MembershipLevel;
import model.Room;

import java.util.Locale;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final Receptionist receptionist;
    private final HousekeepingUser housekeepingUser;
    private final Manager manager;
    private final CommandHistory commandHistory;

    public ConsoleUI(
            Receptionist receptionist,
            HousekeepingUser housekeepingUser,
            Manager manager,
            CommandHistory commandHistory) {

        this.scanner = new Scanner(System.in);
        this.receptionist = receptionist;
        this.housekeepingUser = housekeepingUser;
        this.manager = manager;
        this.commandHistory = commandHistory;
    }

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== HOTELHUB ==========");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("0. Exit");
            System.out.print("Choose your role: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    receptionistMenu();
                    break;

                case 2:
                    housekeepingMenu();
                    break;

                case 3:
                    managerMenu();
                    break;

                case 0:
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void receptionistMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n--- RECEPTIONIST MENU ---");
            System.out.println("1. Create Booking");
            System.out.println("2. Check In");
            System.out.println("3. Check Out");
            System.out.println("4. Cancel Booking");
            System.out.println("5. Undo");
            System.out.println("6. Redo");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = readInt();

            try {
                CommandResult result;

                switch (choice) {
                    case 1:
                        result = receptionist.createBooking(readBookingBuilder());
                        printResult(result);
                        break;

                    case 2:
                        result = receptionist.checkIn(
                                readBookingId());
                        printResult(result);
                        break;

                    case 3:
                        result = receptionist.checkOut(
                                readBookingId());
                        printResult(result);
                        break;

                    case 4:
                        result = receptionist.cancelBooking(
                                readBookingId());
                        printResult(result);
                        break;

                    case 5:
                        printResult(receptionist.undo());
                        break;

                    case 6:
                        printResult(receptionist.redo());
                        break;

                    case 0:
                        back = true;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (RuntimeException exception) {
                System.out.println(
                        "Error: " + exception.getMessage());
            }
        }
    }

    private void housekeepingMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n--- HOUSEKEEPING MENU ---");
            System.out.println("1. View My Tasks");
            System.out.println("2. Start Cleaning");
            System.out.println("3. Complete Cleaning");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = readInt();

            try {
                switch (choice) {

                    case 1:
                        List<HousekeepingTask> tasks =
                                housekeepingUser.viewMyTasks();

                        if (tasks.isEmpty()) {
                            System.out.println("No tasks assigned.");
                        } else {
                            for (HousekeepingTask task : tasks) {
                                System.out.println(task);
                            }
                        }
                        break;

                    case 2:
                        System.out.print("Enter Task ID: ");
                        housekeepingUser.startCleaning(
                                Integer.parseInt(scanner.nextLine().trim()));

                        System.out.println(
                                "Cleaning started successfully.");
                        break;

                    case 3:
                        System.out.print("Enter Task ID: ");
                        housekeepingUser.completeCleaning(
                                Integer.parseInt(scanner.nextLine().trim()));

                        System.out.println(
                                "Cleaning completed successfully.");
                        break;

                    case 0:
                        back = true;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (RuntimeException exception) {
                System.out.println(
                        "Error: " + exception.getMessage());
            }
        }
    }

    private void managerMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n--- MANAGER MENU ---");
            System.out.println("1. View Reports");
            System.out.println("2. Export Report");
            System.out.println("3. View Command History Status");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = readInt();

            try {
                switch (choice) {

                    case 1: {
                        LocalDate from = readDate("Start date (yyyy-MM-dd): ");
                        LocalDate to = readDate("End date (yyyy-MM-dd): ");

                        manager.viewReport(from, to);
                        break;
                    }

                    case 2: {
                        LocalDate from = readDate("Start date (yyyy-MM-dd): ");
                        LocalDate to = readDate("End date (yyyy-MM-dd): ");

                        System.out.print(
                                "Enter output file path: ");

                        String path = scanner.nextLine().trim();

                        manager.exportReport(
                                from,
                                to,
                                Paths.get(path));

                        System.out.println(
                                "Report exported successfully.");
                        break;
                    }

                    case 3:
                        System.out.println(
                                "Commands available to Undo: "
                                + commandHistory.getUndoCount());

                        System.out.println(
                                "Commands available to Redo: "
                                + commandHistory.getRedoCount());
                        break;

                    case 0:
                        back = true;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IOException | RuntimeException exception) {
                System.out.println(
                        "Error: " + exception.getMessage());
            }
        }
    }


    private BookingBuilder readBookingBuilder() {
        System.out.print("Room number: ");
        Room room = receptionist.findRoom(readInt());

        System.out.print("Guest name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Guest email: ");
        Email email = new Email(scanner.nextLine().trim());
        System.out.print("Phone (optional): ");
        String phone = scanner.nextLine().trim();
        System.out.print("Membership (REGULAR/SILVER/GOLD): ");
        MembershipLevel membership = MembershipLevel.valueOf(
                scanner.nextLine().trim().toUpperCase(Locale.ROOT));

        LocalDate checkIn = readDate("Check-in (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out (yyyy-MM-dd): ");

        BookingBuilder builder = new BookingBuilder()
                .guest(new Guest(name, email, phone, membership))
                .room(room)
                .stay(checkIn, checkOut);

        System.out.print("Extras (comma-separated EXTRA_BED, AIRPORT_PICKUP, LATE_CHECKOUT or blank): ");
        String extras = scanner.nextLine().trim();
        if (!extras.isEmpty()) {
            for (String extra : extras.split(",")) {
                builder.addExtra(BookingExtra.valueOf(
                        extra.trim().toUpperCase(Locale.ROOT)));
            }
        }

        System.out.print("Special requests (optional): ");
        builder.specialRequests(scanner.nextLine());
        return builder;
    }

    private String readBookingId() {
        System.out.print("Enter Booking ID: ");
        return scanner.nextLine().trim();
    }

    private int readInt() {

        while (true) {
            String value = scanner.nextLine().trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.print(
                        "Invalid number. Try again: ");
            }
        }
    }

    private LocalDate readDate(String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException exception) {
                System.out.println(
                        "Invalid date. Use yyyy-MM-dd.");
            }
        }
    }

    private void printResult(CommandResult result) {
        System.out.println(result);
    }
}
