package pharmacy;

import com.google.inject.Guice;
import com.google.inject.Injector;
import jakarta.inject.Inject;
import pharmacy.domain.Customer;
import pharmacy.domain.EPrescriptionVerificationService;
import pharmacy.domain.MedicationReminder;
import pharmacy.domain.OrderItem;
import pharmacy.domain.Pharmacist;
import pharmacy.domain.PharmacyOrder;
import pharmacy.domain.Provisor;
import pharmacy.reporting.HtmlReportGenerator;
import pharmacy.services.storage.IOrderStorageService;

public class Main {
    private final IOrderStorageService storage;
    private final HtmlReportGenerator reportGenerator;

    @Inject
    public Main(IOrderStorageService storage, HtmlReportGenerator reportGenerator) {
        this.storage = storage;
        this.reportGenerator = reportGenerator;
    }

    public void run() {
        storage.initialize();
        storage.resetDemonstrationData();

        System.out.println("=== Імітаційна система аптечної мережі ===");
        Customer customer = new Customer("Олена");
        Pharmacist pharmacist = new Pharmacist("Марія");
        Provisor provisor = new Provisor("Ірина");
        EPrescriptionVerificationService verification = new EPrescriptionVerificationService();

        PharmacyOrder invalidOrder = customer.createReservation("order-001", storage);
        invalidOrder.addItem(new OrderItem("item-001", invalidOrder.getId(), "Амоксицилін", true));
        if (!invalidOrder.confirm(verification, false)) {
            System.out.println("Електронний рецепт не чинний.");
        }

        PharmacyOrder validOrder = customer.createReservation("order-002", storage);
        validOrder.addItem(new OrderItem("item-002", validOrder.getId(), "Амоксицилін", true));
        validOrder.confirm(verification, true);

        PharmacyOrder otcOrder = customer.createReservation("order-003", storage);
        otcOrder.addItem(new OrderItem("item-003", otcOrder.getId(), "Вітамін C", false));
        otcOrder.confirm(verification, false);

        PharmacyOrder cancellableOrder = customer.createReservation("order-004", storage);
        cancellableOrder.addItem(new OrderItem(
                "item-004", cancellableOrder.getId(), "Парацетамол", false));
        cancellableOrder.confirm(verification, false);
        pharmacist.cancelOrder(cancellableOrder);

        pharmacist.fulfillOrder(validOrder);
        MedicationReminder reminder = new MedicationReminder(validOrder.getItems().get(0));
        customer.receiveReminder(reminder);
        System.out.println(customer.getName() + ": " + customer.getReminder().getMessage());
        System.out.println(provisor.review(validOrder.getItems().get(0)));

        System.out.println("\nДані, перечитані з SQLite:");
        for (PharmacyOrder order : storage.readOrders()) {
            System.out.printf("Замовлення %s: %s, стан %s%n",
                    order.getId(), order.getCustomerName(), order.getState());
            for (OrderItem item : order.getItems()) {
                System.out.printf("  - %s (рецепт: %s)%n",
                        item.getMedicationName(),
                        item.isPrescriptionRequired() ? "потрібен" : "не потрібен");
            }
        }

        reportGenerator.generate();
        System.out.println("\nСтатичну сторінку створено: target/pharmacy-report.html");
        System.out.println("Демонстрацію завершено.");
    }

    public static void main(String[] args) {
        Injector injector = Guice.createInjector(new PharmacyModule());
        Main main = injector.getInstance(Main.class);
        main.run();
    }
}
