import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.Test;

public class FoodProductTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 27);

    @Test
    public void tooteOnAegunudKuiParimEnneOnMoodas() {
        FoodProduct milk = new FoodProduct("Piim", 1.19, 3, "2026-11-26");
        assertTrue(milk.isExpired(TODAY));
    }

    @Test
    public void parimEnnePaevalTooteVeelEiOleAegunud() {
        FoodProduct milk = new FoodProduct("Piim", 1.19, 3, "2026-11-27");
        assertFalse(milk.isExpired(TODAY));
    }

    @Test
    public void viganeKuupaevAnnabArusaadavaVea() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new FoodProduct("Piim", 1.19, 3, "31.12.2026"));
        assertTrue(error.getMessage().contains("AAAA-KK-PP"));
    }

    @Test
    public void laduLeiabAinultAegunudTooted() {
        Inventory inventory = new Inventory();
        inventory.addProduct(new FoodProduct("Vana leib", 2.0, 1, "2026-11-01"));
        inventory.addProduct(new FoodProduct("Värske leib", 2.0, 1, "2026-12-01"));
        inventory.addProduct(new ElectronicProduct("Laadija", 10.0, 1, 12));

        List<Product> expired = inventory.findExpired(TODAY);

        assertEquals(1, expired.size());
        assertEquals("Vana leib", expired.get(0).getName());
    }
}
