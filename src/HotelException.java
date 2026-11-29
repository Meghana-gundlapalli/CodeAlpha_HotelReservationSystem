/** Thrown when a reservation operation violates a business rule. */
public class HotelException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public HotelException(String message) {
        super(message);
    }
}
