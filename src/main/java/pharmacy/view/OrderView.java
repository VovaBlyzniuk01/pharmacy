package pharmacy.view;

import java.util.LinkedHashMap;
import java.util.Map;
import pharmacy.controller.OrderController.Result;

public class OrderView {
    public Map<String, Object> render(Result<?> result) {
        Map<String, Object> response = new LinkedHashMap<>();
        if (result.code() != null) {
            response.put("code", result.code());
        }
        if (result.body() instanceof String message) {
            response.put("error", message);
        } else if (result.body() != null) {
            response.put("data", result.body());
        }
        return response;
    }
}
