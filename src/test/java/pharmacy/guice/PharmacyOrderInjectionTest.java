package pharmacy.guice;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.IOrderStorageService;

class PharmacyOrderInjectionTest {
    private static class TestStorage implements IOrderStorageService {
        private PharmacyOrder saved;

        @Override
        public void initialize() {
        }

        @Override
        public void resetDemonstrationData() {
        }

        @Override
        public void saveOrder(PharmacyOrder order) {
            saved = order;
        }

        @Override
        public List<PharmacyOrder> readOrders() {
            return List.of();
        }
    }

    @Test
    void pharmacyOrderReceivesStorageThroughConstructor() {
        TestStorage storage = new TestStorage();
        PharmacyOrder order =
                new PharmacyOrder("test-order", new Customer("Клієнт"), storage);
        order.addItem(new OrderItem("test-item", "test-order", "Ліки", false));

        assertSame(order, storage.saved);
    }
}
