package pharmacy;

import com.google.inject.AbstractModule;
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.services.storage.SqliteOrderStorageService;
import pharmacy.infrastructure.web.IWebServer;
import pharmacy.infrastructure.web.JavalinWebServer;

public class PharmacyModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(IOrderStorageService.class).to(SqliteOrderStorageService.class);
        bind(IWebServer.class).to(JavalinWebServer.class);
    }
}
