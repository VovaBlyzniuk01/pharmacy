package pharmacy.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.SqliteOrderStorageService;

class SqliteOrderStorageReadTest {
    @TempDir
    Path temporaryDirectory;
    private SqliteOrderStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new SqliteOrderStorageService(temporaryDirectory.resolve("read.db"));
        storage.initialize();
    }

    @Test
    void readsOrdersWithComposedItems() {
        PharmacyOrder order = new PharmacyOrder("read-order", new Customer("Олена"), storage);
        order.addPersistedItem(new OrderItem(
                "read-item", "read-order", "Вітамін C", false));
        storage.saveOrder(order);

        PharmacyOrder read = storage.findOrder("read-order").orElseThrow();
        assertEquals("Олена", read.getCustomerName());
        assertEquals(1, read.getItems().size());
        assertEquals("Вітамін C", read.getItems().get(0).getMedicationName());
    }

    @Test
    void returnsEmptyWhenDatabaseHasNoOrder() {
        assertTrue(storage.findOrder("missing").isEmpty());
    }
}
