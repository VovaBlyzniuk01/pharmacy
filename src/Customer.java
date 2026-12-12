public class Customer extends PharmacyParticipant implements IMedicationReservation {
    private MedicationReminder reminder;

    public Customer(String name) {
        super(name);
    }

    @Override
    public PharmacyOrder createReservation() {
        return new PharmacyOrder(this);
    }

    @Override
    public void receiveReminder(MedicationReminder reminder) {
        this.reminder = reminder;
    }

    public MedicationReminder getReminder() {
        return reminder;
    }
}
