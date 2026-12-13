package pharmacy.reporting;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pharmacy.services.storage.SqliteOrderStorageService;

class StaticReportTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void generatedReportUsesNoNetworkServerOrExternalResources() throws Exception {
        SqliteOrderStorageService storage =
                new SqliteOrderStorageService(temporaryDirectory.resolve("report.db"));
        storage.initialize();
        storage.resetDemonstrationData();

        Path report = temporaryDirectory.resolve("local.html");
        new HtmlReportGenerator(storage, report).generate();
        String html = Files.readString(report);

        assertTrue(html.contains("<!doctype html>"));
        assertFalse(html.contains("http://"));
        assertFalse(html.contains("https://"));
    }
}
