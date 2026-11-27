import java.util.Comparator;

/**
 * Sortimisviisid toodete nimekirjale. Iga väärtus teab ise oma võrdlusreeglit,
 * seega uue sortimisviisi lisamiseks ei pea Inventory ega menüü koodi muutma.
 */
public enum ProductSort {

    NAME("nimi (A–Ü)", Comparator.comparing(p -> p.getName().toLowerCase())),
    PRICE_ASC("hind (odavam enne)", Comparator.comparingDouble(Product::getPrice)),
    PRICE_DESC("hind (kallim enne)", Comparator.comparingDouble(Product::getPrice).reversed()),
    QUANTITY("kogus (väiksem enne)", Comparator.comparingInt(Product::getQuantity)),
    VALUE_DESC("laoväärtus (suurem enne)", Comparator.comparingDouble(Product::getTotalValue).reversed());

    private final String label;
    private final Comparator<Product> comparator;

    ProductSort(String label, Comparator<Product> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String getLabel() {
        return label;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}
