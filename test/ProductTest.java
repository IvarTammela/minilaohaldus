import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ProductTest {

    @Test
    public void koguseVahendamineVahendabLaoseisu() {
        Product product = new ElectronicProduct("Hiir", 10.0, 5, 12);
        product.decreaseQuantity(3);
        assertEquals(2, product.getQuantity());
    }

    @Test
    public void suuremaKoguseEemaldamineAnnabVea() {
        Product product = new ElectronicProduct("Hiir", 10.0, 2, 12);
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> product.decreaseQuantity(5));
        assertEquals("Laos on ainult 2 tk.", error.getMessage());
        assertEquals("kogus ei tohi vea korral muutuda", 2, product.getQuantity());
    }

    @Test
    public void negatiivneHindAnnabVea() {
        assertThrows(IllegalArgumentException.class, () -> new ElectronicProduct("Hiir", -1.0, 1, 12));
    }

    @Test
    public void viimaseTukiEemaldamiselOnTooteOtsas() {
        Product product = new ElectronicProduct("Hiir", 10.0, 1, 12);
        product.decreaseQuantity(1);
        assertTrue(product.isOutOfStock());
    }
}
