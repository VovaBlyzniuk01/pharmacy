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
        this.id = id;
        this.customer = customer;
        this.storage = storage;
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
