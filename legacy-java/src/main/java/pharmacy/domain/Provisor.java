package pharmacy.domain;

public class Provisor extends PharmacyParticipant {
    public Provisor(String name) {
        super(name);
    }

    public String review(OrderItem item) {
        return "Провізор " + getName() + " провів огляд ліків «"
                + item.getMedicationName() + "»: огляд завершено.";
    }
}
