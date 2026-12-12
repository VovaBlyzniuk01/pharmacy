package pharmacy.services.storage;

import java.util.List;
import pharmacy.domain.PharmacyOrder;

public interface IOrderStorageService {
    void initialize();

    void resetDemonstrationData();

    void saveOrder(PharmacyOrder order);

    List<PharmacyOrder> readOrders();
}
