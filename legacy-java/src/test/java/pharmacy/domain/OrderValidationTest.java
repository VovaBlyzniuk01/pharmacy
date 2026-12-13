package pharmacy.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.services.storage.SqliteOrderStorageService;
import java.nio.file.Path;

class OrderValidationTest {
    @Test
    void acceptsCanonicalR1ThroughR6Values() {
        IOrderStorageService storage =
                new SqliteOrderStorageService(Path.of("target", "validation.db"));
        PharmacyOrder order = new PharmacyOrder("order-1", new Customer("Клієнт"), storage);
        order.setState(PharmacyOrder.State.Draft);
        order.addPersistedItem(new OrderItem(
                "item-1", "order-1", "Амоксицилін", true));

        assertDoesNotThrow(order::validateForCreateOrReplace);
    }

    @Test
    void rejectsInvalidCustomerStateMedicationAndItemList() {
        IOrderStorageService storage =
                new SqliteOrderStorageService(Path.of("target", "validation.db"));

        assertThrows(IllegalArgumentException.class,
                () -> PharmacyOrder.validateCustomerName(""));
        assertThrows(IllegalArgumentException.class,
                () -> OrderItem.validateMedicationName(" "));
        assertThrows(IllegalArgumentException.class,
                () -> new OrderItem("item-1", "", "Амоксицилін", true));

        PharmacyOrder order = new PharmacyOrder("order-1", new Customer("Клієнт"), storage);
        assertThrows(IllegalArgumentException.class,
                order::validateForCreateOrReplace);
    }
}
