import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class SortAndFilterTest {

    private Inventory inventory;

    @Before
    public void setUp() {
        inventory = new Inventory();
        inventory.addProduct(new FoodProduct("Leib", 2.49, 10, "2026-12-01"));
        inventory.addProduct(new ElectronicProduct("Kõrvaklapid", 39.90, 2, 24));
        inventory.addProduct(new FoodProduct("Apelsin", 0.50, 100, "2026-12-10"));
    }

    @Test
    public void sorteeribHinnaJargiKasvavalt() {
        List<Product> sorted = inventory.list(null, ProductSort.PRICE_ASC);
        assertEquals("Apelsin", sorted.get(0).getName());
        assertEquals("Kõrvaklapid", sorted.get(2).getName());
    }

    @Test
    public void filtreeribKategooriaJargiJaSorteeribNimeJargi() {
        List<Product> food = inventory.list("Toit", ProductSort.NAME);
        assertEquals(2, food.size());
        assertEquals("Apelsin", food.get(0).getName());
        assertEquals("Leib", food.get(1).getName());
    }

    @Test
    public void sortimineEiMuudaLaoJarjekorda() {
        inventory.list(null, ProductSort.VALUE_DESC);
        assertEquals("Leib", inventory.getAllProducts().iterator().next().getName());
    }
}
