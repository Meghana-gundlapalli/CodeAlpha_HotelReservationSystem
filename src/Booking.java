import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A guest reservation for a room between check-in (inclusive) and check-out (exclusive). */
public class Booking {
    public enum Status { CONFIRMED, CANCELLED }

    private final String id;
    private final String guestName;
    private final int roomNumber;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final BigDecimal totalAmount;
    private final String paymentReference;
    private Status status;
    private BigDecimal refundAmount;

    public Booking(String id, String guestName, int roomNumber, LocalDate checkIn, LocalDate checkOut,
                   BigDecimal totalAmount, String paymentReference, Status status, BigDecimal refundAmount) {
        this.id = id;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.paymentReference = paymentReference;
        this.status = status;
        this.refundAmount = refundAmount;
    }

    public String getId() { return id; }
    public String getGuestName() { return guestName; }
    public int getRoomNumber() { return roomNumber; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getPaymentReference() { return paymentReference; }
    public Status getStatus() { return status; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public boolean isConfirmed() { return status == Status.CONFIRMED; }
    public long getNights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    public void cancel(BigDecimal refund) {
        this.status = Status.CANCELLED;
        this.refundAmount = refund;
    }

    /** True if this booking occupies the room on any night within [from, to). */
    public boolean overlaps(LocalDate from, LocalDate to) {
        return isConfirmed() && checkIn.isBefore(to) && from.isBefore(checkOut);
    }
}
