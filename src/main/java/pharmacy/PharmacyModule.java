package pharmacy;

import com.google.inject.AbstractModule;
import pharmacy.services.storage.IOrderStorageService;
import pharmacy.services.storage.SqliteOrderStorageService;

public class PharmacyModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(IOrderStorageService.class).to(SqliteOrderStorageService.class);
    }
}
