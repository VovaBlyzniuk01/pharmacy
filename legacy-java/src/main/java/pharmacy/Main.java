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
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.infrastructure.web.IWebServer;

public class Main {
    private final IOrderStorageService storage;
    private final IWebServer webServer;

    @Inject
    public Main(IOrderStorageService storage, IWebServer webServer) {
        this.storage = storage;
        this.webServer = webServer;
    }

    public void run() {
        storage.initialize();
        webServer.start();
    }

    public static void main(String[] args) {
        Injector injector = Guice.createInjector(new PharmacyModule());
        Main main = injector.getInstance(Main.class);
        main.run();
    }
}
