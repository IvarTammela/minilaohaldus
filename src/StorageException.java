/** Andmete lugemise või salvestamise viga (fail puudub õigustega, rida on vigane jne). */
public class StorageException extends Exception {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
