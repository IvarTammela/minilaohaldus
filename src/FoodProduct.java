import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FoodProduct extends Product {

    private final LocalDate bestBefore;

    public FoodProduct(String name, double price, int quantity, LocalDate bestBefore) {
        super(name, price, quantity);
        if (bestBefore == null) {
            throw new IllegalArgumentException("Toidukaubal peab olema parim enne kuupäev.");
        }
        this.bestBefore = bestBefore;
    }

    /** Mugavuskonstruktor tekstilise kuupäeva jaoks kujul AAAA-KK-PP. */
    public FoodProduct(String name, double price, int quantity, String bestBefore) {
        this(name, price, quantity, parseDate(bestBefore));
    }

    /** Teisendab teksti kuupäevaks. Vigase teksti korral visatakse arusaadava teatega erind. */
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Vigane kuupäev \"" + text + "\". Kasuta kuju AAAA-KK-PP.");
        }
    }

    public LocalDate getBestBefore() {
        return bestBefore;
    }

    /** Toode on aegunud, kui parim enne kuupäev on enne antud päeva. */
    @Override
    public boolean isExpired(LocalDate today) {
        return bestBefore.isBefore(today);
    }

    @Override
    public String getCategory() {
        return "Toit";
    }

    @Override
    public String getExtraInfo() {
        return "parim enne: " + bestBefore;
    }
}
