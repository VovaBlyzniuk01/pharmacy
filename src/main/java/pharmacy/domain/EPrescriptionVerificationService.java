package pharmacy.domain;

public class EPrescriptionVerificationService {
    public boolean verify(OrderItem item, boolean validPrescription) {
        if (!item.isPrescriptionRequired()) {
            return true;
        }
        return validPrescription;
    }
}
