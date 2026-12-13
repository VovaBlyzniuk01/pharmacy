package pharmacy.domain;

public abstract class PharmacyParticipant {
    private final String name;

    protected PharmacyParticipant(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
