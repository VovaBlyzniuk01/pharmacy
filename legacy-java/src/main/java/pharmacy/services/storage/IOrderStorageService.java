package pharmacy.services.storage;

import java.util.List;
import java.util.Optional;
import pharmacy.domain.PharmacyOrder;

public interface IOrderStorageService {
    void initialize();

    void resetDemonstrationData();

    void saveOrder(PharmacyOrder order);

    List<PharmacyOrder> readOrders();

    default Optional<PharmacyOrder> findOrder(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return readOrders().stream()
                .filter(order -> id.equals(order.getId()))
                .findFirst();
    }

    default void replaceOrder(PharmacyOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Замовлення не може бути null");
        }
        saveOrder(order);
    }

    default void deleteOrder(String id) {
        throw new UnsupportedOperationException(
                "Операція видалення замовлення не підтримується цією реалізацією");
    }
}
