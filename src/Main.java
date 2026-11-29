import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console interface for the Hotel Reservation System. */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final PaymentService PAYMENTS = new PaymentService();

    private static BookingRepository repository;
    private static Hotel hotel;

    public static void main(String[] args) {
        repository = new BookingRepository(Path.of("data", "bookings.csv"));
        hotel = new Hotel(loadBookings());

        System.out.println("=== Hotel Reservation System ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> showRoomCategories();
                    case 2 -> searchRooms();
                    case 3 -> makeReservation();
                    case 4 -> cancelReservation();
                    case 5 -> viewBooking();
                    case 6 -> running = false;
                    default -> System.out.println("Invalid option. Please choose 1-6.");
                }
            } catch (HotelException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static List<Booking> loadBookings() {
        try {
            return repository.loadAll();
        } catch (IOException e) {
            System.out.println("Warning: " + e.getMessage() + " Starting with no bookings.");
            return List.of();
        }
    }

    private static void save() {
        try {
            repository.saveAll(hotel.getBookings());
        } catch (IOException e) {
            System.out.println("Warning: could not save bookings: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n1. View room categories");
        System.out.println("2. Search available rooms");
        System.out.println("3. Make a reservation");
        System.out.println("4. Cancel a reservation");
        System.out.println("5. View booking details");
        System.out.println("6. Exit");
    }

    private static void showRoomCategories() {
        System.out.printf("%n%-10s %-14s %s%n", "Category", "Rate / night", "Rooms");
        for (RoomCategory category : RoomCategory.values()) {
            long count = hotel.getRooms().stream().filter(r -> r.category() == category).count();
            System.out.printf("%-10s Rs. %-9.2f %d%n", category.getLabel(), category.getPricePerNight(), count);
        }
    }

    private static void searchRooms() {
        RoomCategory category = readCategory(true);
        LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");
        List<Room> available = hotel.searchAvailable(category, checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("No rooms available for those dates.");
            return;
        }
        System.out.printf("%n%-6s %-10s %-14s %s%n", "Room", "Category", "Rate / night", "Total");
        for (Room r : available) {
            System.out.printf("%-6d %-10s Rs. %-9.2f Rs. %.2f%n", r.number(), r.category().getLabel(),
                    r.category().getPricePerNight(), hotel.quote(r, checkIn, checkOut));
        }
    }

    private static void makeReservation() {
        System.out.print("Guest name: ");
        String guest = SCANNER.nextLine();
        RoomCategory category = readCategory(false);
        LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");

        List<Room> available = hotel.searchAvailable(category, checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("No " + category.getLabel() + " rooms available for those dates.");
            return;
        }
        System.out.println("Available rooms: " + available.stream().map(r -> String.valueOf(r.number())).toList());
        int roomNumber = readInt("Room number to book: ");
        Room room = available.stream().filter(r -> r.number() == roomNumber).findFirst()
                .orElseThrow(() -> new HotelException("Room " + roomNumber + " is not in the available list."));

        BigDecimal total = hotel.quote(room, checkIn, checkOut);
        System.out.printf("Total for %d night(s): Rs. %.2f%n", java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut), total);

        String paymentReference = collectPayment(total);
        Booking booking = hotel.book(guest, roomNumber, checkIn, checkOut, paymentReference);
        save();
        System.out.println("\nBooking confirmed!");
        printBooking(booking);
    }

    private static String collectPayment(BigDecimal total) {
        System.out.println("Payment method: 1. Card  2. UPI  3. Pay at hotel");
        int method = readInt("Choose payment method: ");
        return switch (method) {
            case 1 -> {
                System.out.print("Card number (simulated, not stored): ");
                yield PAYMENTS.payByCard(SCANNER.nextLine(), total);
            }
            case 2 -> {
                System.out.print("UPI ID (simulated): ");
                yield PAYMENTS.payByUpi(SCANNER.nextLine().trim(), total);
            }
            case 3 -> PAYMENTS.payAtHotel();
            default -> throw new HotelException("Invalid payment method.");
        };
    }

    private static void cancelReservation() {
        System.out.print("Booking ID: ");
        String id = SCANNER.nextLine();
        Booking booking = hotel.cancel(id);
        save();
        System.out.printf("Booking %s cancelled. Refund: Rs. %.2f%n", booking.getId(), booking.getRefundAmount());
    }

    private static void viewBooking() {
        System.out.println("1. Search by booking ID  2. Search by guest name");
        int choice = readInt("Choose: ");
        if (choice == 1) {
            System.out.print("Booking ID: ");
            Booking b = hotel.findBooking(SCANNER.nextLine())
                    .orElseThrow(() -> new HotelException("Booking not found."));
            printBooking(b);
        } else if (choice == 2) {
            System.out.print("Guest name: ");
            List<Booking> found = hotel.findByGuest(SCANNER.nextLine());
            if (found.isEmpty()) {
                System.out.println("No bookings found for that guest.");
            }
            found.forEach(Main::printBooking);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void printBooking(Booking b) {
        System.out.println("----------------------------------");
        System.out.println("Booking ID  : " + b.getId());
        System.out.println("Guest       : " + b.getGuestName());
        System.out.println("Room        : " + b.getRoomNumber());
        System.out.println("Stay        : " + b.getCheckIn() + " to " + b.getCheckOut() + " (" + b.getNights() + " nights)");
        System.out.printf("Amount      : Rs. %.2f%n", b.getTotalAmount());
        System.out.println("Payment ref : " + b.getPaymentReference());
        System.out.println("Status      : " + b.getStatus());
        if (!b.isConfirmed()) {
            System.out.printf("Refund      : Rs. %.2f%n", b.getRefundAmount());
        }
        System.out.println("----------------------------------");
    }

    private static RoomCategory readCategory(boolean allowAny) {
        while (true) {
            System.out.println("Category: 1. Standard  2. Deluxe  3. Suite" + (allowAny ? "  4. Any" : ""));
            int choice = readInt("Choose category: ");
            if (choice >= 1 && choice <= 3) return RoomCategory.values()[choice - 1];
            if (allowAny && choice == 4) return null;
            System.out.println("Invalid category.");
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(SCANNER.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Please use the format yyyy-MM-dd (e.g. 2026-12-15).");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}
