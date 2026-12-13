package pharmacy.guice;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.Test;
import pharmacy.PharmacyModule;
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.services.storage.SqliteOrderStorageService;

class PharmacyModuleTest {
    @Test
    void moduleBindsStorageInterfaceToSqliteImplementation() {
        Injector injector = Guice.createInjector(new PharmacyModule());
        IOrderStorageService storage = injector.getInstance(IOrderStorageService.class);

        assertInstanceOf(SqliteOrderStorageService.class, storage);
    }
}
