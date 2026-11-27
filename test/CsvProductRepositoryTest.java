import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class CsvProductRepositoryTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void salvestatudTootedLaetakseUuestiSamadenaAndmetega() throws Exception {
        Path file = folder.getRoot().toPath().resolve("ladu.csv");
        Inventory inventory = new Inventory();
        inventory.addProduct(new FoodProduct("Piim 2,5%; \"Alma\"", 1.19, 24, "2026-11-25"));
        inventory.addProduct(new ElectronicProduct("USB-C laadija", 14.99, 0, 12));

        new CsvProductRepository(file).save(inventory.getAllProducts());
        // Uus repositooriumi objekt sama failiga = rakenduse taaskäivitus
        List<Product> loaded = new CsvProductRepository(file).load();

        assertEquals(2, loaded.size());
        FoodProduct milk = (FoodProduct) loaded.get(0);
        assertEquals("Piim 2,5%; \"Alma\"", milk.getName());
        assertEquals(1.19, milk.getPrice(), 0.0001);
        assertEquals(24, milk.getQuantity());
        assertEquals(LocalDate.of(2026, 11, 25), milk.getBestBefore());
        ElectronicProduct charger = (ElectronicProduct) loaded.get(1);
        assertEquals(12, charger.getWarrantyMonths());
    }

    @Test
    public void puuduvFailAnnabTuhjaLao() throws Exception {
        CsvProductRepository repository = new CsvProductRepository(folder.getRoot().toPath().resolve("pole.csv"));
        assertFalse(repository.exists());
        assertTrue(repository.load().isEmpty());
    }

    @Test
    public void viganeRidaAnnabVeaKoosReaNumbriga() throws Exception {
        Path file = folder.getRoot().toPath().resolve("vigane.csv");
        Files.writeString(file, "liik;nimi;hind;kogus;lisa\nTOIT;\"Leib\";kaks eurot;3;2026-12-01\n",
                StandardCharsets.UTF_8);

        StorageException error = assertThrows(StorageException.class, () -> new CsvProductRepository(file).load());
        assertTrue(error.getMessage(), error.getMessage().contains("rida 2"));
    }
}
