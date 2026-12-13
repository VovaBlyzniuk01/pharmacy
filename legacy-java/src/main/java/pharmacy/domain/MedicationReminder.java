package pharmacy.domain;

public class MedicationReminder {
    private final OrderItem item;

    public MedicationReminder(OrderItem item) {
        this.item = item;
    }

    public String getMessage() {
        return "Нагадування: прийняти ліки «" + item.getMedicationName() + "» за призначенням.";
    }
}
