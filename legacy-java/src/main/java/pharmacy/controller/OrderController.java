package pharmacy.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.inject.Inject;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;
import pharmacy.services.storage.IOrderStorageService;

public class OrderController {
    public record Result<T>(int status, String code, T body) {}

    private final IOrderStorageService storage;

    @Inject
    public OrderController(IOrderStorageService storage) {
        this.storage = storage;
    }

    public Result<?> listOrders() {
        try {
            return new Result<>(200, null, toMaps(storage.readOrders()));
        } catch (RuntimeException exception) {
            return new Result<>(500, "STORAGE_ERROR", exception.getMessage());
        }
    }

    public Result<?> getOrder(String id) {
        if (id == null || id.isBlank()) {
            return new Result<>(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим");
        }
        try {
            return storage.findOrder(id)
                    .map(order -> new Result<Object>(200, null, toMap(order)))
                    .orElseGet(() -> new Result<>(404, "NOT_FOUND", "R2: Замовлення не знайдено"));
        } catch (RuntimeException exception) {
            return new Result<>(500, "STORAGE_ERROR", exception.getMessage());
        }
    }

    public Result<?> createOrder(Map<String, Object> payload) {
        try {
            PharmacyOrder order = orderFromPayload(payload);
            if (storage.findOrder(order.getId()).isPresent()) {
                return new Result<>(409, "CONFLICT", "Замовлення з таким ID вже існує");
            }
            order.validateForCreateOrReplace();
            storage.replaceOrder(order);
            return new Result<>(201, null, toMap(storage.findOrder(order.getId()).orElse(order)));
        } catch (IllegalArgumentException exception) {
            return new Result<>(400, "VALIDATION_ERROR", exception.getMessage());
        } catch (RuntimeException exception) {
            return new Result<>(500, "STORAGE_ERROR", exception.getMessage());
        }
    }

    public Result<?> replaceOrder(String id, Map<String, Object> payload) {
        if (id == null || id.isBlank()) {
            return new Result<>(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим");
        }
        try {
            if (storage.findOrder(id).isEmpty()) {
                return new Result<>(404, "NOT_FOUND", "R2: Замовлення не знайдено");
            }
            PharmacyOrder order = orderFromPayload(payload);
            if (!id.equals(order.getId())) {
                return new Result<>(400, "VALIDATION_ERROR",
                        "R1: ID у маршруті й тіло запиту повинні совпадати");
            }
            order.validateForCreateOrReplace();
            storage.replaceOrder(order);
            return new Result<>(200, null, toMap(storage.findOrder(id).orElse(order)));
        } catch (IllegalArgumentException exception) {
            return new Result<>(400, "VALIDATION_ERROR", exception.getMessage());
        } catch (RuntimeException exception) {
            return new Result<>(500, "STORAGE_ERROR", exception.getMessage());
        }
    }

    public Result<?> deleteOrder(String id) {
        if (id == null || id.isBlank()) {
            return new Result<>(400, "VALIDATION_ERROR", "R1: ID замовлення є обов'язковим");
        }
        try {
            if (storage.findOrder(id).isEmpty()) {
                return new Result<>(404, "NOT_FOUND", "R2: Замовлення не знайдено");
            }
            storage.deleteOrder(id);
            return new Result<>(204, null, null);
        } catch (IllegalArgumentException exception) {
            return new Result<>(400, "VALIDATION_ERROR", exception.getMessage());
        } catch (RuntimeException exception) {
            return new Result<>(500, "STORAGE_ERROR", exception.getMessage());
        }
    }

    private PharmacyOrder orderFromPayload(Map<String, Object> payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Тіло запиту є обов'язковим");
        }
        String id = text(payload.get("id"));
        String customerName = text(payload.get("customerName"));
        PharmacyOrder.validateId(id);
        PharmacyOrder.validateCustomerName(customerName);

        String stateText = text(payload.get("state"));
        PharmacyOrder.State state;
        try {
            state = PharmacyOrder.State.valueOf(stateText);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("R4: Неприпустимий стан замовлення");
        }
        PharmacyOrder.validateState(state);

        Object itemValue = payload.get("items");
        if (!(itemValue instanceof List<?> items) || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "R6: Замовлення має містити щонайменше одну позицію");
        }

        PharmacyOrder order = new PharmacyOrder(id, new Customer(customerName), storage);
        order.setState(state);
        for (Object itemObject : items) {
            if (!(itemObject instanceof Map<?, ?> item)) {
                throw new IllegalArgumentException("R6: Некоректне представлення позиції");
            }
            String itemId = text(item.get("id"));
            String medicationName = text(item.get("medicationName"));
            Object prescriptionValue = item.get("prescriptionRequired");
            if (!(prescriptionValue instanceof Boolean prescriptionRequired)) {
                throw new IllegalArgumentException(
                        "R6: prescriptionRequired має бути явним булевим значенням");
            }
            OrderItem.validateId(itemId);
            OrderItem.validateMedicationName(medicationName);
            order.addPersistedItem(new OrderItem(
                    itemId, id, medicationName, prescriptionRequired));
        }
        return order;
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static List<Map<String, Object>> toMaps(List<PharmacyOrder> orders) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (PharmacyOrder order : orders) {
            result.add(toMap(order));
        }
        return result;
    }

    private static Map<String, Object> toMap(PharmacyOrder order) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", order.getId());
        result.put("customerName", order.getCustomerName());
        result.put("state", order.getState().name());
        List<Map<String, Object>> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            Map<String, Object> itemMap = new LinkedHashMap<>();
            itemMap.put("id", item.getId());
            itemMap.put("orderId", item.getOrderId());
            itemMap.put("medicationName", item.getMedicationName());
            itemMap.put("prescriptionRequired", item.isPrescriptionRequired());
            items.add(itemMap);
        }
        result.put("items", items);
        return result;
    }
}
