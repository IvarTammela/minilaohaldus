import java.util.Scanner;

/** Käivituspunkt: paneb rakenduse osad kokku ja käivitab menüü. */
public class Main {

    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        addSampleProducts(inventory);
        InputReader input = new InputReader(new Scanner(System.in));
        new InventoryApp(inventory, input).run();
    }

    private static void addSampleProducts(Inventory inventory) {
        inventory.addProduct(new FoodProduct("Piim 2,5%", 1.19, 24, "2026-11-25"));
        inventory.addProduct(new FoodProduct("Rukkileib", 2.49, 15, "2026-11-20"));
        inventory.addProduct(new ElectronicProduct("Juhtmevabad kõrvaklapid", 39.90, 6, 24));
        inventory.addProduct(new ElectronicProduct("USB-C laadija", 14.99, 0, 12));
    }
}
