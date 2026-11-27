import java.nio.file.Path;
import java.util.Scanner;

/** Käivituspunkt: paneb rakenduse osad kokku ja käivitab menüü. */
public class Main {

    /** Andmefail; teise faili saab anda käsurea argumendiga: java -cp out Main minuladu.csv */
    private static final String DEFAULT_DATA_FILE = "data/products.csv";

    public static void main(String[] args) {
        Path dataFile = Path.of(args.length > 0 ? args[0] : DEFAULT_DATA_FILE);
        ProductRepository repository = new CsvProductRepository(dataFile);
        Inventory inventory = new Inventory();

        try {
            if (repository.exists()) {
                repository.load().forEach(inventory::addProduct);
            } else {
                addSampleProducts(inventory);
                repository.save(inventory.getAllProducts());
            }
        } catch (StorageException e) {
            // Vigast faili üle ei kirjuta: kasutaja saab selle ise parandada ja uuesti käivitada.
            ConsoleUi.error(e.getMessage());
            ConsoleUi.info("Paranda või kustuta fail ja käivita rakendus uuesti.");
            System.exit(1);
        }

        InputReader input = new InputReader(new Scanner(System.in));
        new InventoryApp(inventory, input, repository).run();
    }

    private static void addSampleProducts(Inventory inventory) {
        inventory.addProduct(new FoodProduct("Piim 2,5%", 1.19, 24, "2026-11-25"));
        inventory.addProduct(new FoodProduct("Rukkileib", 2.49, 15, "2026-12-20"));
        inventory.addProduct(new ElectronicProduct("Juhtmevabad kõrvaklapid", 39.90, 6, 24));
        inventory.addProduct(new ElectronicProduct("USB-C laadija", 14.99, 0, 12));
    }
}
