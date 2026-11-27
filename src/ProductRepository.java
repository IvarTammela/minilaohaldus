import java.util.Collection;
import java.util.List;

/**
 * Kuhu ja kuidas tooteid salvestatakse. InventoryApp sõltub ainult sellest liidesest,
 * mitte konkreetsest failivormingust: CSV asemel võiks hiljem olla näiteks andmebaas.
 */
public interface ProductRepository {

    /** Loeb salvestatud tooted. Kui midagi pole veel salvestatud, tagastab tühja nimekirja. */
    List<Product> load() throws StorageException;

    /** Salvestab kõik tooted, asendades varasema seisu. */
    void save(Collection<Product> products) throws StorageException;

    /** Kas varem salvestatud andmed on olemas. */
    boolean exists();
}
