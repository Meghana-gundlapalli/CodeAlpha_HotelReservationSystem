import java.math.BigDecimal;
import java.util.UUID;

/** Simulated payment gateway. No real money or card data is processed or stored. */
public class PaymentService {

    /** Validates the card number (Luhn check) and returns a simulated payment reference. */
    public String payByCard(String cardNumber, BigDecimal amount) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{13,19}") || !passesLuhn(digits)) {
            throw new HotelException("Payment declined: invalid card number.");
        }
        return newReference("CARD");
    }

    public String payByUpi(String upiId, BigDecimal amount) {
        if (upiId == null || !upiId.matches("[\\w.\\-]{2,}@[\\w]{2,}")) {
            throw new HotelException("Payment declined: invalid UPI ID (expected format name@bank).");
        }
        return newReference("UPI");
    }

    public String payAtHotel() {
        return newReference("PAH");
    }

    private static String newReference(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
