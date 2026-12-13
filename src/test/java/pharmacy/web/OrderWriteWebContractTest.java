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
import pharmacy.infrastructure.web.JavalinWebServer;
import pharmacy.services.storage.SqliteOrderStorageService;
import pharmacy.view.OrderView;

class OrderWriteWebContractTest {
    private static JavalinWebServer server;
    private static SqliteOrderStorageService storage;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() {
        storage = new SqliteOrderStorageService(
                Path.of("target", "web-write-test.db"));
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
    void postAndPutReturnSuccessContract() throws IOException, InterruptedException {
        String postBody = """
                {"id":"web-order","customerName":"Олена","state":"Draft","items":[
                {"id":"item-1","medicationName":"Ліки","prescriptionRequired":false}]}
                """;
        HttpResponse<String> post = client.send(HttpRequest.newBuilder(
                        URI.create("http://localhost:8080/api/orders"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(201, post.statusCode());

        String putBody = """
                {"id":"web-order","customerName":"Марія","state":"Confirmed","items":[
                {"id":"item-2","medicationName":"Нові ліки","prescriptionRequired":true}]}
                """;
        HttpResponse<String> put = client.send(HttpRequest.newBuilder(
                        URI.create("http://localhost:8080/api/orders/web-order"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(putBody))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, put.statusCode());
    }
}
