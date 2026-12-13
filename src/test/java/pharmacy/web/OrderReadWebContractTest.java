package pharmacy.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pharmacy.controller.OrderController;
import pharmacy.infrastructure.web.JavalinWebServer;
import pharmacy.services.storage.SqliteOrderStorageService;
import pharmacy.view.OrderView;

class OrderReadWebContractTest {
    private static JavalinWebServer server;
    private static SqliteOrderStorageService storage;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() {
        storage = new SqliteOrderStorageService(
                Path.of("target", "web-read-test.db"));
        storage.initialize();
        server = new JavalinWebServer(new OrderController(storage), new OrderView());
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

    @BeforeEach
    void resetDatabase() {
        storage.resetDemonstrationData();
    }

    @Test
    void getOrdersReturnsEmptyArrayAndGetMissingReturns404()
            throws IOException, InterruptedException {
        HttpResponse<String> list = client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:8080/api/orders")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, list.statusCode());
        assertTrue(list.body().contains("\"data\":[]"));

        HttpResponse<String> missing = client.send(
                HttpRequest.newBuilder(URI.create(
                        "http://localhost:8080/api/orders/missing")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(404, missing.statusCode());
    }
}
