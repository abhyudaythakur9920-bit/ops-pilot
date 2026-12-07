package opspilot;

/** Incident category with its base SLA time (hours to resolve) and a priority weight. */
public enum Category {
    NETWORK("Network", 4, 25),
    HARDWARE("Hardware", 24, 15),
    SOFTWARE("Software", 12, 15),
    SECURITY("Security", 2, 30),
    ACCOUNT("Account Access", 8, 20),
    OTHER("Other", 48, 5);

    private final String label;
    private final int slaHours;
    private final int weight;

    Category(String label, int slaHours, int weight) {
        this.label = label;
        this.slaHours = slaHours;
        this.weight = weight;
    }

    public String getLabel() { return label; }
    public int getSlaHours() { return slaHours; }
    public int getWeight() { return weight; }
}
