package pharmacy.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.infrastructure.web.JavalinWebServer;
import pharmacy.services.storage.SqliteOrderStorageService;
import pharmacy.view.OrderView;

class OrderDeleteWebContractTest {
    private static JavalinWebServer server;
    private static SqliteOrderStorageService storage;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() {
        storage = new SqliteOrderStorageService(
                Path.of("target", "web-delete-test.db"));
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
    void deleteReturns204AndRepeatReturns404() throws IOException, InterruptedException {
        PharmacyOrder order =
                new PharmacyOrder("delete-web-order", new Customer("Олена"), storage);
        order.addPersistedItem(new OrderItem(
                "delete-web-item", "delete-web-order", "Ліки", false));
        storage.saveOrder(order);

        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://localhost:8080/api/orders/delete-web-order"))
                .DELETE().build();
        HttpResponse<String> deleted = client.send(
                request, HttpResponse.BodyHandlers.ofString());
        assertEquals(204, deleted.statusCode());

        HttpResponse<String> repeated = client.send(
                request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, repeated.statusCode());
    }
}
