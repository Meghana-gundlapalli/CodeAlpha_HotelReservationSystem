import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores bookings in a CSV file:
 * id,guestName,roomNumber,checkIn,checkOut,totalAmount,paymentReference,status,refundAmount
 */
public class BookingRepository {
    private final Path file;

    public BookingRepository(Path file) {
        this.file = file;
    }

    public List<Booking> loadAll() throws IOException {
        List<Booking> bookings = new ArrayList<>();
        if (!Files.exists(file)) {
            return bookings;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                bookings.add(new Booking(p[0], p[1], Integer.parseInt(p[2]),
                        LocalDate.parse(p[3]), LocalDate.parse(p[4]), new BigDecimal(p[5]),
                        p[6], Booking.Status.valueOf(p[7]), new BigDecimal(p[8])));
            }
        } catch (RuntimeException e) {
            throw new IOException("Bookings file is corrupted: " + e.getMessage(), e);
        }
        return bookings;
    }

    public void saveAll(List<Booking> bookings) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(String.join(",", b.getId(), b.getGuestName(), String.valueOf(b.getRoomNumber()),
                    b.getCheckIn().toString(), b.getCheckOut().toString(), b.getTotalAmount().toPlainString(),
                    b.getPaymentReference(), b.getStatus().name(), b.getRefundAmount().toPlainString()));
        }
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
