import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Core reservation logic: availability search, booking and cancellation. */
public class Hotel {
    private static final BigDecimal LATE_CANCEL_REFUND_RATE = new BigDecimal("0.50");
    private static final long FREE_CANCELLATION_DAYS = 2;

    private final List<Room> rooms = new ArrayList<>();
    private final List<Booking> bookings;

    public Hotel(List<Booking> existingBookings) {
        this.bookings = new ArrayList<>(existingBookings);
        // Rooms 101-104 Standard, 201-203 Deluxe, 301-302 Suite
        for (int n = 101; n <= 104; n++) rooms.add(new Room(n, RoomCategory.STANDARD));
        for (int n = 201; n <= 203; n++) rooms.add(new Room(n, RoomCategory.DELUXE));
        for (int n = 301; n <= 302; n++) rooms.add(new Room(n, RoomCategory.SUITE));
    }

    public List<Room> searchAvailable(RoomCategory category, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        return rooms.stream()
                .filter(r -> category == null || r.category() == category)
                .filter(r -> isAvailable(r.number(), checkIn, checkOut))
                .toList();
    }

    public BigDecimal quote(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return room.category().getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }

    /** Creates a confirmed booking after payment has succeeded. */
    public Booking book(String guestName, int roomNumber, LocalDate checkIn, LocalDate checkOut,
                        String paymentReference) {
        if (guestName == null || guestName.isBlank() || guestName.contains(",")) {
            throw new HotelException("Guest name is required and cannot contain commas.");
        }
        validateDates(checkIn, checkOut);
        Room room = findRoom(roomNumber)
                .orElseThrow(() -> new HotelException("Room " + roomNumber + " does not exist."));
        if (!isAvailable(roomNumber, checkIn, checkOut)) {
            throw new HotelException("Room " + roomNumber + " is not available for those dates.");
        }
        Booking booking = new Booking(nextBookingId(), guestName.trim(), roomNumber, checkIn, checkOut,
                quote(room, checkIn, checkOut), paymentReference, Booking.Status.CONFIRMED, BigDecimal.ZERO);
        bookings.add(booking);
        return booking;
    }

    /** Cancels a booking. Full refund if 2+ days before check-in, otherwise 50%. */
    public Booking cancel(String bookingId) {
        Booking booking = findBooking(bookingId)
                .orElseThrow(() -> new HotelException("No booking found with ID " + bookingId + "."));
        if (!booking.isConfirmed()) {
            throw new HotelException("Booking " + bookingId + " is already cancelled.");
        }
        if (!booking.getCheckIn().isAfter(LocalDate.now())) {
            throw new HotelException("Bookings cannot be cancelled on or after the check-in date.");
        }
        long daysBefore = ChronoUnit.DAYS.between(LocalDate.now(), booking.getCheckIn());
        BigDecimal refund = daysBefore >= FREE_CANCELLATION_DAYS
                ? booking.getTotalAmount()
                : booking.getTotalAmount().multiply(LATE_CANCEL_REFUND_RATE).setScale(2, RoundingMode.HALF_UP);
        booking.cancel(refund);
        return booking;
    }

    public Optional<Booking> findBooking(String bookingId) {
        return bookings.stream().filter(b -> b.getId().equalsIgnoreCase(bookingId.trim())).findFirst();
    }

    public List<Booking> findByGuest(String guestName) {
        return bookings.stream()
                .filter(b -> b.getGuestName().equalsIgnoreCase(guestName.trim()))
                .toList();
    }

    public List<Booking> getBookings() { return List.copyOf(bookings); }
    public List<Room> getRooms() { return List.copyOf(rooms); }

    private Optional<Room> findRoom(int number) {
        return rooms.stream().filter(r -> r.number() == number).findFirst();
    }

    private boolean isAvailable(int roomNumber, LocalDate from, LocalDate to) {
        return bookings.stream()
                .filter(b -> b.getRoomNumber() == roomNumber)
                .noneMatch(b -> b.overlaps(from, to));
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isBefore(LocalDate.now())) {
            throw new HotelException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new HotelException("Check-out must be after check-in.");
        }
    }

    private String nextBookingId() {
        int max = bookings.stream()
                .mapToInt(b -> Integer.parseInt(b.getId().substring(2)))
                .max().orElse(1000);
        return "BK" + (max + 1);
    }
}
