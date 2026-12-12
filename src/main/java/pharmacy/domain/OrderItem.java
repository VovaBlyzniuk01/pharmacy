package pharmacy.domain;

public class OrderItem {
    private final String id;
    private final String orderId;
    private final String medicationName;
    private final boolean prescriptionRequired;

    public OrderItem(String id, String orderId, String medicationName, boolean prescriptionRequired) {
        this.id = id;
        this.orderId = orderId;
        this.medicationName = medicationName;
        this.prescriptionRequired = prescriptionRequired;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public boolean isPrescriptionRequired() {
        return prescriptionRequired;
    }
}
