package pharmacy.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.SqliteOrderStorageService;

class SqliteOrderStorageWriteTest {
    @TempDir
    Path temporaryDirectory;
    private SqliteOrderStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new SqliteOrderStorageService(temporaryDirectory.resolve("write.db"));
        storage.initialize();
    }

    @Test
    void replacesItemsAtomicallyWithPutPayload() {
        PharmacyOrder initial = new PharmacyOrder("replace-order", new Customer("Олена"), storage);
        initial.addPersistedItem(new OrderItem(
                "old-item", "replace-order", "Старі ліки", false));
        storage.saveOrder(initial);

        PharmacyOrder replacement =
                new PharmacyOrder("replace-order", new Customer("Марія"), storage);
        replacement.setState(PharmacyOrder.State.Confirmed);
        replacement.addPersistedItem(new OrderItem(
                "new-item", "replace-order", "Нові ліки", true));
        storage.replaceOrder(replacement);

        PharmacyOrder read = storage.findOrder("replace-order").orElseThrow();
        assertEquals("Марія", read.getCustomerName());
        assertEquals(1, read.getItems().size());
        assertEquals("new-item", read.getItems().get(0).getId());
        assertEquals("Нові ліки", read.getItems().get(0).getMedicationName());
    }
}
