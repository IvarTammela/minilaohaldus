import java.time.LocalDate;
import java.util.List;

/**
 * Menüü ja kasutaja tegevused. Ei tegele ise andmetega (seda teeb Inventory)
 * ega konsooli kujundusega (seda teeb ConsoleUi), vaid seob need kokku.
 */
public class InventoryApp {

    private final Inventory inventory;
    private final InputReader input;
    private final ProductRepository repository;

    public InventoryApp(Inventory inventory, InputReader input, ProductRepository repository) {
        this.inventory = inventory;
        this.input = input;
        this.repository = repository;
    }

    public void run() {
        ConsoleUi.banner();
        boolean running = true;
        while (running) {
            ConsoleUi.menu();
            String choice = input.readLine("Vali tegevus");
            switch (choice) {
                case "1" -> showAllProducts();
                case "2" -> addProduct();
                case "3" -> changeQuantity();
                case "4" -> searchProduct();
                case "5" -> showTotalValue();
                case "6" -> showExpired();
                case "7" -> showSortedAndFiltered();
                case "8" -> removeProduct();
                case "0" -> running = false;
                default -> ConsoleUi.error("Tundmatu valik. Sisesta number 0–8.");
            }
        }
        ConsoleUi.info("Head aega!");
    }

    private void showAllProducts() {
        ConsoleUi.section("Kõik tooted");
        ConsoleUi.productTable(inventory.getAllProducts());
    }

    private void addProduct() {
        ConsoleUi.section("Uus toode");
        System.out.println("   1 = toidukaup, 2 = elektroonika");
        int type = input.readInt("Toote liik", 1, 2);
        String name = input.readText("Nimi");
        if (inventory.findByName(name) != null) {
            ConsoleUi.error("Selle nimega toode on juba laos. Kasuta koguse muutmist.");
            return;
        }
        double price = input.readPrice("Hind (€)");
        int quantity = input.readInt("Kogus", 0, Integer.MAX_VALUE);

        Product product;
        if (type == 1) {
            LocalDate bestBefore = input.readDate("Parim enne (AAAA-KK-PP)");
            product = new FoodProduct(name, price, quantity, bestBefore);
        } else {
            int warranty = input.readInt("Garantii (kuudes)", 0, 120);
            product = new ElectronicProduct(name, price, quantity, warranty);
        }

        inventory.addProduct(product);
        ConsoleUi.success("Toode \"" + product.getName() + "\" lisatud.");
        saveChanges();
    }

    private void changeQuantity() {
        ConsoleUi.section("Koguse muutmine");
        String name = input.readText("Toote täpne nimi");
        Product product = inventory.findByName(name);
        if (product == null) {
            ConsoleUi.error("Toodet \"" + name + "\" ei leitud.");
            return;
        }
        ConsoleUi.info(product.getName() + ": laos praegu " + product.getQuantity() + " tk");
        int change = input.readInt("Muutus (nt 5 lisab, -3 eemaldab)", Integer.MIN_VALUE, Integer.MAX_VALUE);

        try {
            if (change > 0) {
                product.increaseQuantity(change);
            } else if (change < 0) {
                product.decreaseQuantity(-change);
            }
            ConsoleUi.success("Uus kogus: " + product.getQuantity() + " tk");
            saveChanges();
        } catch (IllegalArgumentException e) {
            ConsoleUi.error(e.getMessage());
        }
    }

    private void searchProduct() {
        ConsoleUi.section("Otsing");
        String text = input.readText("Otsitav nimi või nime osa");
        List<Product> found = inventory.searchByName(text);
        if (found.isEmpty()) {
            ConsoleUi.error("Ühtegi toodet ei leitud.");
            return;
        }
        ConsoleUi.success("Leiti " + found.size() + " toode(t):");
        ConsoleUi.productTable(found);
    }

    private void removeProduct() {
        ConsoleUi.section("Toote eemaldamine");
        String name = input.readText("Toote täpne nimi");
        Product product = inventory.findByName(name);
        if (product == null) {
            ConsoleUi.error("Toodet \"" + name + "\" ei leitud.");
            return;
        }
        String answer = input.readLine("Eemaldan \"" + product.getName() + "\" (" + product.getQuantity()
                + " tk). Kas oled kindel? (j/e)");
        if (!answer.equalsIgnoreCase("j")) {
            ConsoleUi.info("Eemaldamine tühistatud.");
            return;
        }
        inventory.removeByName(name);
        ConsoleUi.success("Toode \"" + product.getName() + "\" eemaldatud.");
        saveChanges();
    }

    /** Salvestab lao seisu pärast iga muudatust, et rakenduse sulgemisel midagi ei kaoks. */
    private void saveChanges() {
        try {
            repository.save(inventory.getAllProducts());
        } catch (StorageException e) {
            ConsoleUi.error("Muudatus on mälus, aga faili salvestamine ebaõnnestus: " + e.getMessage());
        }
    }

    private void showSortedAndFiltered() {
        ConsoleUi.section("Sorteeri ja filtreeri");
        System.out.println("   0 = kõik, 1 = ainult toit, 2 = ainult elektroonika");
        int categoryChoice = input.readInt("Kategooria", 0, 2);
        String category = switch (categoryChoice) {
            case 1 -> "Toit";
            case 2 -> "Elektroonika";
            default -> null;
        };

        ProductSort[] sorts = ProductSort.values();
        for (int i = 0; i < sorts.length; i++) {
            System.out.println("   " + (i + 1) + " = " + sorts[i].getLabel());
        }
        ProductSort sort = sorts[input.readInt("Sorteeri", 1, sorts.length) - 1];

        ConsoleUi.productTable(inventory.list(category, sort));
    }

    private void showExpired() {
        ConsoleUi.section("Aegunud tooted");
        LocalDate today = LocalDate.now();
        List<Product> expired = inventory.findExpired(today);
        if (expired.isEmpty()) {
            ConsoleUi.success("Aegunud tooteid pole (täna " + today + ").");
            return;
        }
        ConsoleUi.error("Aegunud tooteid: " + expired.size() + " (täna " + today + ")");
        ConsoleUi.productTable(expired);
    }

    private void showTotalValue() {
        ConsoleUi.section("Koguväärtus");
        ConsoleUi.productTable(inventory.getAllProducts());
        ConsoleUi.totalBox(inventory.getTotalValue(), inventory.size());
    }
}
