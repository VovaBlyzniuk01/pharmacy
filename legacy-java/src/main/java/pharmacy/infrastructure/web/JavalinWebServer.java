package pharmacy.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.http.Context;
import jakarta.inject.Inject;
import java.util.Map;
import pharmacy.controller.OrderController;
import pharmacy.view.OrderView;

public class JavalinWebServer implements IWebServer {
    private final OrderController controller;
    private final OrderView view;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Javalin app;

    @Inject
    public JavalinWebServer(OrderController controller, OrderView view) {
        this.controller = controller;
        this.view = view;
    }

    @Override
    public void start() {
        app = Javalin.create(config -> {
            config.staticFiles.add("/public");
        });

        app.exception(IllegalArgumentException.class, (exception, ctx) ->
                ctx.status(400).json(view.render(
                        new OrderController.Result<>(
                                400, "VALIDATION_ERROR", exception.getMessage()))));

        app.get("/api/orders", ctx -> respond(ctx, controller.listOrders()));
        app.get("/api/orders/{id}", ctx ->
                respond(ctx, controller.getOrder(ctx.pathParam("id"))));
        app.post("/api/orders", ctx ->
                respond(ctx, controller.createOrder(payload(ctx))));
        app.put("/api/orders/{id}", ctx ->
                respond(ctx, controller.replaceOrder(ctx.pathParam("id"), payload(ctx))));
        app.delete("/api/orders/{id}", ctx ->
                respond(ctx, controller.deleteOrder(ctx.pathParam("id"))));

        app.start(8080);
    }

    @Override
    public void stop() {
        if (app != null) {
            app.stop();
        }
    }

    private Map<String, Object> payload(Context context) {
        try {
            return objectMapper.readValue(context.body(), Map.class);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Некоректний JSON запиту");
        }
    }

    private void respond(Context context, OrderController.Result<?> result) {
        context.status(result.status());
        if (result.status() == 204) {
            context.result("");
            return;
        }
        context.json(view.render(result));
    }
}
