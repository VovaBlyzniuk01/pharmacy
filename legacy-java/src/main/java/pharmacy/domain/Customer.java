package pharmacy.domain;

import pharmacy.services.storage.IOrderStorageService;

public class Customer extends PharmacyParticipant implements IMedicationReservation {
    private MedicationReminder reminder;

    public Customer(String name) {
        super(name);
    }

    @Override
    public PharmacyOrder createReservation() {
        throw new UnsupportedOperationException("Для створення замовлення потрібне сховище.");
    }

    public PharmacyOrder createReservation(IOrderStorageService storage) {
        return new PharmacyOrder("order-" + System.nanoTime(), this, storage);
    }

    public PharmacyOrder createReservation(String id, IOrderStorageService storage) {
        return new PharmacyOrder(id, this, storage);
    }

    @Override
    public void receiveReminder(MedicationReminder reminder) {
        this.reminder = reminder;
    }

    public MedicationReminder getReminder() {
        return reminder;
    }
}
