import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class InventoryTest {

    private Inventory inventory;

    @Before
    public void setUp() {
        inventory = new Inventory();
        inventory.addProduct(new ElectronicProduct("USB-C laadija", 15.0, 2, 12));
        inventory.addProduct(new ElectronicProduct("Kõrvaklapid", 40.0, 1, 24));
    }

    @Test
    public void samaNimegaTootetEiSaaTeistKordaLisada() {
        boolean added = inventory.addProduct(new ElectronicProduct("usb-c LAADIJA", 9.0, 1, 6));
        assertFalse(added);
        assertEquals(2, inventory.size());
    }

    @Test
    public void osalineOtsingLeiabToote() {
        List<Product> found = inventory.searchByName("laad");
        assertEquals(1, found.size());
        assertEquals("USB-C laadija", found.get(0).getName());
    }

    @Test
    public void koguvaartusOnHinnaJaKoguseKorrutisteSumma() {
        assertEquals(15.0 * 2 + 40.0, inventory.getTotalValue(), 0.0001);
    }

    @Test
    public void tapneOtsingEiArvestaTyhikuidJaSuurtahti() {
        assertTrue(inventory.findByName("  kõrvaklapid ") != null);
    }
}
