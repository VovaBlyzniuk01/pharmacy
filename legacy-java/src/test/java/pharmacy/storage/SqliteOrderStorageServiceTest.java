package pharmacy.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.SqliteOrderStorageService;

class SqliteOrderStorageServiceTest {
    @TempDir
    Path temporaryDirectory;
    private SqliteOrderStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new SqliteOrderStorageService(temporaryDirectory.resolve("orders.db"));
        storage.initialize();
        storage.resetDemonstrationData();
    }

    @Test
    void savesAndReadsComposedOrderItems() {
        Customer customer = new Customer("Олена");
        PharmacyOrder order = new PharmacyOrder("order-1", customer, storage);
        order.addItem(new OrderItem("item-1", "order-1", "Амоксицилін", true));

        var readOrders = storage.readOrders();
        assertEquals(1, readOrders.size());
        assertEquals("Олена", readOrders.get(0).getCustomerName());
        assertEquals("Амоксицилін",
                readOrders.get(0).getItems().get(0).getMedicationName());
        assertTrue(readOrders.get(0).getItems().get(0).isPrescriptionRequired());
    }

    @Test
    void repeatedResetRemainsDeterministic() {
        Customer customer = new Customer("Олена");
        PharmacyOrder order = new PharmacyOrder("order-1", customer, storage);
        order.addItem(new OrderItem("item-1", "order-1", "Вітамін C", false));
        storage.resetDemonstrationData();

        PharmacyOrder second = new PharmacyOrder("order-1", customer, storage);
        second.addItem(new OrderItem("item-1", "order-1", "Вітамін C", false));

        assertEquals(1, storage.readOrders().size());
        assertFalse(storage.readOrders().get(0).getItems().get(0).isPrescriptionRequired());
    }
}
