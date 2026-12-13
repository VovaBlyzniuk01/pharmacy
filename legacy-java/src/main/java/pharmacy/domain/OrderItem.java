package pharmacy.domain;

public class OrderItem {
    private final String id;
    private final String orderId;
    private final String medicationName;
    private final boolean prescriptionRequired;

    public OrderItem(String id, String orderId, String medicationName, boolean prescriptionRequired) {
        validateId(id);
        validateOrderId(orderId);
        validateMedicationName(medicationName);
        this.id = id;
        this.orderId = orderId;
        this.medicationName = medicationName;
        this.prescriptionRequired = prescriptionRequired;
    }

    public static void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("R1: ID позиції є обов'язковим");
        }
    }

    public static void validateOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("R2: ID замовлення позиції є обов'язковим");
        }
    }

    public static void validateMedicationName(String medicationName) {
        if (medicationName == null || medicationName.isBlank()
                || medicationName.length() > 100) {
            throw new IllegalArgumentException(
                    "R5: Назва ліків має містити від 1 до 100 символів");
        }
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
