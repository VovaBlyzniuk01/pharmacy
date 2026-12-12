import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PharmacyOrder {
    public enum State {
        Draft,
        AwaitingPrescriptionVerification,
        Confirmed,
        Fulfilled,
        Cancelled
    }

    private final Customer customer;
    private final List<OrderItem> items = new ArrayList<>();
    private State state = State.Draft;

    public PharmacyOrder(Customer customer) {
        this.customer = customer;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public State getState() {
        return state;
    }

    public void addItem(OrderItem item) {
        if (state == State.Draft) {
            items.add(item);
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
        return true;
    }

    public boolean fulfill() {
        if (state != State.Confirmed) {
            return false;
        }
        state = State.Fulfilled;
        return true;
    }

    public boolean cancel() {
        if (state == State.Confirmed || state == State.Draft
                || state == State.AwaitingPrescriptionVerification) {
            state = State.Cancelled;
            return true;
        }
        return false;
    }
}
