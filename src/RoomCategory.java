import java.math.BigDecimal;

/** Room categories with their nightly rates. */
public enum RoomCategory {
    STANDARD("Standard", "1500.00"),
    DELUXE("Deluxe", "2500.00"),
    SUITE("Suite", "4500.00");

    private final String label;
    private final BigDecimal pricePerNight;

    RoomCategory(String label, String pricePerNight) {
        this.label = label;
        this.pricePerNight = new BigDecimal(pricePerNight);
    }

    public String getLabel() { return label; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
}
