public class OrderItem {
    private final String medicationName;
    private final boolean prescriptionRequired;

    public OrderItem(String medicationName, boolean prescriptionRequired) {
        this.medicationName = medicationName;
        this.prescriptionRequired = prescriptionRequired;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public boolean isPrescriptionRequired() {
        return prescriptionRequired;
    }
}
