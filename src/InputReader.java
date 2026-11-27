import java.time.LocalDate;
import java.util.Scanner;

/**
 * Loeb kasutaja sisendit ja küsib uuesti, kuni sisend on korrektne.
 * Eraldi klassis, et menüüloogika (InventoryApp) ei peaks sisendi kontrolli kordama.
 */
public class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String label) {
        ConsoleUi.prompt(label);
        return scanner.nextLine().trim();
    }

    public String readText(String label) {
        while (true) {
            String input = readLine(label);
            if (!input.isEmpty()) {
                return input;
            }
            ConsoleUi.error("Väli ei tohi olla tühi.");
        }
    }

    public int readInt(String label, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(label));
                if (value >= min && value <= max) {
                    return value;
                }
                ConsoleUi.error("Arv peab olema vahemikus " + min + "–" + max + ".");
            } catch (NumberFormatException e) {
                ConsoleUi.error("Sisesta täisarv.");
            }
        }
    }

    public LocalDate readDate(String label) {
        while (true) {
            try {
                return FoodProduct.parseDate(readLine(label));
            } catch (IllegalArgumentException e) {
                ConsoleUi.error(e.getMessage());
            }
        }
    }

    public double readPrice(String label) {
        while (true) {
            try {
                // Lubame ka eestipärast komakohta: 2,49
                double value = Double.parseDouble(readLine(label).replace(',', '.'));
                if (value >= 0) {
                    return value;
                }
                ConsoleUi.error("Hind ei tohi olla negatiivne.");
            } catch (NumberFormatException e) {
                ConsoleUi.error("Sisesta arv, näiteks 2.49");
            }
        }
    }
}
