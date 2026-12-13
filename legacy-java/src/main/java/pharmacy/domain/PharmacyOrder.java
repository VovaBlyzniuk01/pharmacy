package pharmacy.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pharmacy.services.storage.IOrderStorageService;

public class PharmacyOrder {
    public enum State {
        Draft,
        AwaitingPrescriptionVerification,
        Confirmed,
        Fulfilled,
        Cancelled
    }

    private final String id;
    private final Customer customer;
    private final IOrderStorageService storage;
    private final List<OrderItem> items = new ArrayList<>();
    private State state = State.Draft;

    public PharmacyOrder(String id, Customer customer, IOrderStorageService storage) {
        validateId(id);
        validateCustomer(customer);
        this.id = id;
        this.customer = customer;
        this.storage = storage;
    }

    public static void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("R1: ID замовлення є обов'язковим");
        }
    }

    public static void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("R3: Ім'я покупця є обов'язковим");
        }
        validateCustomerName(customer.getName());
    }

    public static void validateCustomerName(String customerName) {
        if (customerName == null || customerName.isBlank()
                || customerName.length() > 100) {
            throw new IllegalArgumentException(
                    "R3: Ім'я покупця має містити від 1 до 100 символів");
        }
    }

    public static void validateState(State state) {
        if (state == null) {
            throw new IllegalArgumentException("R4: Стан замовлення є обов'язковим");
        }
    }

    public void validateForCreateOrReplace() {
        validateId(id);
        validateCustomer(customer);
        validateState(state);
        if (items.isEmpty()) {
            throw new IllegalArgumentException(
                    "R6: Замовлення має містити щонайменше одну позицію");
        }
        for (OrderItem item : items) {
            if (!getId().equals(item.getOrderId())) {
                throw new IllegalArgumentException(
                        "R2: Позиція посилається на інше замовлення");
            }
            OrderItem.validateMedicationName(item.getMedicationName());
        }
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customer.getName();
    }

    public Customer getCustomer() {
        return customer;
    }

    public IOrderStorageService getStorage() {
        return storage;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addPersistedItem(OrderItem item) {
        if (item != null) {
            items.add(item);
        }
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public void addItem(OrderItem item) {
        if (state == State.Draft) {
            items.add(item);
            storage.saveOrder(this);
        }
    }

    public boolean confirm(EPrescriptionVerificationService service, boolean validPrescription) {
        if (state != State.Draft && state != State.AwaitingPrescriptionVerification) {
            return false;
        }
        if (items.isEmpty()) {
            state = State.Draft;
            return false;
        }

        for (OrderItem item : items) {
            if (item.isPrescriptionRequired()) {
                state = State.AwaitingPrescriptionVerification;
                if (!service.verify(item, validPrescription)) {
                    return false;
                }
            }
        }
        state = State.Confirmed;
        storage.saveOrder(this);
        return true;
    }

    public boolean fulfill() {
        if (state != State.Confirmed) {
            return false;
        }
        state = State.Fulfilled;
        storage.saveOrder(this);
        return true;
    }

    public boolean cancel() {
        if (state == State.Confirmed || state == State.Draft
                || state == State.AwaitingPrescriptionVerification) {
            state = State.Cancelled;
            storage.saveOrder(this);
            return true;
        }
        return false;
    }
}
