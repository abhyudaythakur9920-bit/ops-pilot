package opspilot;

/** How urgent an incident is. */
public enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL;

    /** Converts a score (0-100) into a priority level. */
    public static Priority fromScore(int score) {
        if (score >= 70) return CRITICAL;
        if (score >= 50) return HIGH;
        if (score >= 30) return MEDIUM;
        return LOW;
    }
}
