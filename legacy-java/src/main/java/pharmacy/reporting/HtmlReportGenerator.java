package pharmacy.reporting;

import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.IOrderStorageService;

public class HtmlReportGenerator {
    private final IOrderStorageService storage;
    private final Path reportPath;

    @Inject
    public HtmlReportGenerator(IOrderStorageService storage) {
        this(storage, Path.of("target", "pharmacy-report.html"));
    }

    public HtmlReportGenerator(IOrderStorageService storage, Path reportPath) {
        this.storage = storage;
        this.reportPath = reportPath;
    }

    public void generate() {
        try {
            Files.deleteIfExists(reportPath);
            List<PharmacyOrder> orders = storage.readOrders();
            Files.createDirectories(reportPath.toAbsolutePath().getParent());

            StringBuilder html = new StringBuilder();
            html.append("<!doctype html>\n<html lang=\"uk\"><head><meta charset=\"UTF-8\">\n");
            html.append("<title>Звіт аптечної мережі</title></head><body>\n");
            html.append("<h1>Замовлення аптечної мережі</h1>\n");

            for (PharmacyOrder order : orders) {
                html.append("<section><h2>Замовлення ").append(escape(order.getId()))
                        .append("</h2>\n");
                html.append("<p>Клієнт: ").append(escape(order.getCustomerName()))
                        .append("</p>\n");
                html.append("<p>Стан: ").append(escape(order.getState().name()))
                        .append("</p><ul>\n");
                for (OrderItem item : order.getItems()) {
                    html.append("<li>")
                            .append("<span>ID позиції: ")
                            .append(escape(item.getId()))
                            .append("</span>; ")
                            .append("<span>ID замовлення позиції: ")
                            .append(escape(item.getOrderId()))
                            .append("</span>; ")
                            .append(escape(item.getMedicationName()))
                            .append(" — рецепт потрібен: ")
                            .append(item.isPrescriptionRequired() ? "так" : "ні")
                            .append("</li>\n");
                }
                html.append("</ul></section>\n");
            }

            html.append("</body></html>\n");
            Path temporary = reportPath.resolveSibling(reportPath.getFileName() + ".tmp");
            Files.writeString(temporary, html, StandardCharsets.UTF_8);
            Files.move(temporary, reportPath, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Не вдалося прочитати БД або створити статичний звіт; HTML не було створено.",
                    exception);
        }
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
