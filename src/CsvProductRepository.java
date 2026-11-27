import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Hoiab tooteid CSV-failis, üks toode real, väljad eraldatud semikooloniga:
 *
 *   TOIT;"Piim 2,5%";1.19;24;2026-11-25
 *   ELEKTROONIKA;"USB-C laadija";14.99;0;12
 *
 * Nimi on jutumärkides, sest selles võib olla koma või semikoolon.
 * Viimane väli sõltub toote liigist: toidul parim enne, elektroonikal garantii kuudes.
 */
public class CsvProductRepository implements ProductRepository {

    private static final String HEADER = "liik;nimi;hind;kogus;lisa";
    private static final String FOOD = "TOIT";
    private static final String ELECTRONIC = "ELEKTROONIKA";

    private final Path file;

    public CsvProductRepository(Path file) {
        this.file = file;
    }

    @Override
    public boolean exists() {
        return Files.exists(file);
    }

    @Override
    public List<Product> load() throws StorageException {
        if (!exists()) {
            return new ArrayList<>();
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Faili " + file + " ei saanud lugeda: " + e.getMessage(), e);
        }

        List<Product> products = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || (i == 0 && line.equals(HEADER))) {
                continue;
            }
            try {
                products.add(parseLine(line));
            } catch (IllegalArgumentException e) {
                throw new StorageException("Vigane rida " + (i + 1) + " failis " + file + ": " + e.getMessage(), e);
            }
        }
        return products;
    }

    @Override
    public void save(Collection<Product> products) throws StorageException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Product product : products) {
            lines.add(toLine(product));
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            // Kirjutame kõigepealt ajutisse faili ja alles siis asendame päris faili,
            // et katkestuse korral ei jääks pooleldi kirjutatud andmefaili.
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Faili " + file + " ei saanud salvestada: " + e.getMessage(), e);
        }
    }

    private String toLine(Product product) {
        String base = String.format(Locale.ROOT, "%s;%s;%.2f;%d;",
                typeOf(product), quote(product.getName()), product.getPrice(), product.getQuantity());
        if (product instanceof FoodProduct food) {
            return base + food.getBestBefore();
        }
        if (product instanceof ElectronicProduct electronic) {
            return base + electronic.getWarrantyMonths();
        }
        throw new IllegalArgumentException("Tundmatu tooteliik: " + product.getClass().getSimpleName());
    }

    private String typeOf(Product product) {
        return product instanceof FoodProduct ? FOOD : ELECTRONIC;
    }

    private Product parseLine(String line) {
        List<String> fields = split(line);
        if (fields.size() != 5) {
            throw new IllegalArgumentException("oodati 5 välja, leiti " + fields.size());
        }
        String type = fields.get(0);
        String name = fields.get(1);
        double price = parseNumber(fields.get(2), "hind");
        int quantity = parseInteger(fields.get(3), "kogus");
        String extra = fields.get(4);

        return switch (type) {
            case FOOD -> new FoodProduct(name, price, quantity, extra);
            case ELECTRONIC -> new ElectronicProduct(name, price, quantity, parseInteger(extra, "garantii"));
            default -> throw new IllegalArgumentException("tundmatu tooteliik \"" + type + "\"");
        };
    }

    private double parseNumber(String text, String field) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " \"" + text + "\" ei ole arv");
        }
    }

    private int parseInteger(String text, String field) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " \"" + text + "\" ei ole täisarv");
        }
    }

    private static String quote(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    /** Jagab rea semikoolonite kohalt, arvestades jutumärkides olevat teksti ühe väljana. */
    static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ';') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("jutumärgid on sulgemata");
        }
        fields.add(current.toString());
        return fields;
    }
}
