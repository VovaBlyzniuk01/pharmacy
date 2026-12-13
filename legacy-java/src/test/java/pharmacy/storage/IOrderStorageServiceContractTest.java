package pharmacy.storage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.services.storage.SqliteOrderStorageService;

class IOrderStorageServiceContractTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void serviceSupportsTheStorageContract() {
        IOrderStorageService storage =
                new SqliteOrderStorageService(temporaryDirectory.resolve("contract.db"));
        assertDoesNotThrow(storage::initialize);
        assertDoesNotThrow(storage::resetDemonstrationData);

        Customer customer = new Customer("Тестовий клієнт");
        PharmacyOrder order = new PharmacyOrder("contract-order", customer, storage);
        order.addItem(new OrderItem(
                "contract-item", order.getId(), "Тестові ліки", false));
        storage.saveOrder(order);

        assertEquals(1, storage.readOrders().size());
    }
}
