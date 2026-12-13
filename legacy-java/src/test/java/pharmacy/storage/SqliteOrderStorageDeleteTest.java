package pharmacy.storage;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.SqliteOrderStorageService;

class SqliteOrderStorageDeleteTest {
    @TempDir
    Path temporaryDirectory;
    private SqliteOrderStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new SqliteOrderStorageService(temporaryDirectory.resolve("delete.db"));
        storage.initialize();
    }

    @Test
    void deletesOrderAndAllItsItems() {
        PharmacyOrder order = new PharmacyOrder("delete-order", new Customer("Олена"), storage);
        order.addPersistedItem(new OrderItem(
                "delete-item", "delete-order", "Ліки", false));
        storage.saveOrder(order);

        storage.deleteOrder("delete-order");

        assertTrue(storage.findOrder("delete-order").isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> storage.deleteOrder("delete-order"));
    }
}
