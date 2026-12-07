package opspilot;

import java.util.ArrayList;
import java.util.List;

/**
 * Calculates how urgent an incident is. Our own point system (no AI):
 *   category points + people affected + location + urgent words = score (max 100)
 */
public class PriorityCalculator {

    private static final String[] URGENT_WORDS = {"down", "outage", "crash", "breach", "hacked", "virus",
            "ransomware", "phishing", "fire", "everyone", "all computers"};
    private static final String[] FAILURE_WORDS = {"not working", "cannot", "unable", "failed", "error", "no internet"};

    public int calculateScore(Incident incident) {
        int total = categoryPoints(incident) + peoplePoints(incident) + locationPoints(incident) + wordPoints(incident);
        return Math.min(100, total);
    }

    public Priority getPriority(int score) {
        return Priority.fromScore(score);
    }

    private int categoryPoints(Incident incident) {
        return incident.getCategory().getWeight();
    }

    private int peoplePoints(Incident incident) {
        int n = incident.getPeopleAffected();
        if (n >= 100) return 25;
        if (n >= 50) return 20;
        if (n >= 20) return 15;
        if (n >= 10) return 10;
        if (n >= 5) return 6;
        if (n >= 2) return 3;
        return 0;
    }

    private int locationPoints(Incident incident) {
        String place = incident.getLocation().toLowerCase();
        if (place.contains("server") || place.contains("data center") || place.contains("exam")) return 15;
        if (place.contains("admin")) return 10;
        if (place.contains("library") || place.contains("lab")) return 8;
        return 0;
    }

    private int wordPoints(Incident incident) {
        String text = incident.getTitle() + " " + incident.getDescription();
        int urgent = Math.min(25, TextUtil.countMatches(text, URGENT_WORDS) * 10);
        int failure = Math.min(8, TextUtil.countMatches(text, FAILURE_WORDS) * 4);
        return urgent + failure;
    }

    /** Shows the user how the score was made (good for the viva). */
    public List<String> explain(Incident incident) {
        List<String> lines = new ArrayList<>();
        lines.add("+" + categoryPoints(incident) + "  category (" + incident.getCategory().getLabel() + ")");
        lines.add("+" + peoplePoints(incident) + "  people affected (" + incident.getPeopleAffected() + ")");
        lines.add("+" + locationPoints(incident) + "  location (" + incident.getLocation() + ")");
        lines.add("+" + wordPoints(incident) + "  urgent / failure words in the text");
        return lines;
    }
}
