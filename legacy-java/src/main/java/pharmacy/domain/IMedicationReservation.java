package pharmacy.domain;

public interface IMedicationReservation {
    PharmacyOrder createReservation();
    void receiveReminder(MedicationReminder reminder);
}
