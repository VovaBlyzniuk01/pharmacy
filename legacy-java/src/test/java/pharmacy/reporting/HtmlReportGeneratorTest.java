package pharmacy.reporting;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.IOrderStorageService;

class HtmlReportGeneratorTest {
    @TempDir
    Path temporaryDirectory;

    private static class ReportStorage implements IOrderStorageService {
        @Override
        public void initialize() {
        }

        @Override
        public void resetDemonstrationData() {
        }

        @Override
        public void saveOrder(PharmacyOrder order) {
        }

        @Override
        public List<PharmacyOrder> readOrders() {
            Customer customer = new Customer("Олена");
            PharmacyOrder order = new PharmacyOrder("order-1", customer, this);
            order.addPersistedItem(
                    new OrderItem("item-1", "order-1", "Вітамін C", false));
            return List.of(order);
        }
    }

    @Test
    void reportIncludesReadOrderData() throws Exception {
        Path report = temporaryDirectory.resolve("report.html");
        HtmlReportGenerator generator =
                new HtmlReportGenerator(new ReportStorage(), report);
        generator.generate();

        String html = Files.readString(report, StandardCharsets.UTF_8);
        assertTrue(html.contains("Вітамін C"));
        assertTrue(html.contains("рецепт потрібен: ні"));
        assertTrue(html.contains("ID позиції: item-1"));
        assertTrue(html.contains("ID замовлення позиції: order-1"));
    }
}
