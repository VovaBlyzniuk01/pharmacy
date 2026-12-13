package pharmacy.domain;

public class Pharmacist extends PharmacyParticipant {
    public Pharmacist(String name) {
        super(name);
    }

    public boolean confirmOrder(PharmacyOrder order,
                                EPrescriptionVerificationService service,
                                boolean validPrescription) {
        return order.confirm(service, validPrescription);
    }

    public boolean fulfillOrder(PharmacyOrder order) {
        return order.fulfill();
    }

    public boolean cancelOrder(PharmacyOrder order) {
        return order.cancel();
    }
}
