package opspilot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The Root Cause Analysis engine (our unique feature).
 * It looks at the incident history and finds problems that keep coming back:
 *   1. the same category at the same location
 *   2. the same keyword appearing in many incidents
 * It uses HashMap to count and TreeMap to sort the result.
 */
public class RootCauseAnalyzer {

    /** Returns report lines. Only groups with at least minCount incidents are shown. */
    public List<String> analyze(List<Incident> allIncidents, int days, int minCount) {
        LocalDateTime start = LocalDateTime.now().minusDays(days);

        // Step 1: keep only recent incidents
        List<Incident> recent = new ArrayList<>();
        for (Incident i : allIncidents) {
            if (i.getCreatedAt().isAfter(start)) recent.add(i);
        }

        // Step 2: group by "category at location" using a HashMap
        Map<String, List<Incident>> byPlace = new HashMap<>();
        for (Incident i : recent) {
            String key = i.getCategory().getLabel() + " problems at " + i.getLocation().trim().toLowerCase();
            if (!byPlace.containsKey(key)) {
                byPlace.put(key, new ArrayList<>());
            }
            byPlace.get(key).add(i);
        }

        // Step 3: sort groups by size. TreeMap sorts by key, so we use the count as the key.
        TreeMap<Integer, List<String>> ranking = new TreeMap<>((a, b) -> b - a);   // biggest first
        for (Map.Entry<String, List<Incident>> entry : byPlace.entrySet()) {
            int count = entry.getValue().size();
            if (count >= minCount) {
                if (!ranking.containsKey(count)) {
                    ranking.put(count, new ArrayList<>());
                }
                ranking.get(count).add(entry.getKey());
            }
        }

        List<String> lines = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<Integer, List<String>> entry : ranking.entrySet()) {
            for (String key : entry.getValue()) {
                List<Incident> group = byPlace.get(key);
                lines.add("#" + rank + "  " + key + "  ->  " + entry.getKey() + " incidents");
                lines.add("     Tickets: " + ticketList(group));
                lines.add("     Suggested area to investigate: " + suggest(group));
                rank++;
            }
        }
        if (lines.isEmpty()) {
            lines.add("No recurring problems found in the last " + days + " days.");
        }

        // Step 4: repeated keywords
        lines.addAll(keywordPart(recent, minCount));
        return lines;
    }

    private List<String> keywordPart(List<Incident> recent, int minCount) {
        Map<String, Integer> wordCount = new HashMap<>();
        for (Incident i : recent) {
            Set<String> words = TextUtil.getWords(i.getTitle() + " " + i.getDescription());
            for (String word : words) {
                wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
            }
        }
        // Put the words in a TreeMap sorted by count (biggest first), words with the same count are joined
        TreeMap<Integer, List<String>> sorted = new TreeMap<>((a, b) -> b - a);
        for (Map.Entry<String, Integer> e : wordCount.entrySet()) {
            if (e.getValue() >= minCount) {
                if (!sorted.containsKey(e.getValue())) {
                    sorted.put(e.getValue(), new ArrayList<>());
                }
                sorted.get(e.getValue()).add(e.getKey());
            }
        }
        List<String> lines = new ArrayList<>();
        if (!sorted.isEmpty()) {
            lines.add("");
            lines.add("Words that keep appearing in incident reports:");
            int shown = 0;
            for (Map.Entry<Integer, List<String>> e : sorted.entrySet()) {
                for (String word : e.getValue()) {
                    if (shown < 5) {
                        lines.add("  \"" + word + "\" appears in " + e.getKey() + " incidents");
                        shown++;
                    }
                }
            }
        }
        return lines;
    }

    private String ticketList(List<Incident> group) {
        StringBuilder sb = new StringBuilder();
        for (Incident i : group) {
            sb.append(i.getTicketNo()).append(' ');
        }
        return sb.toString().trim();
    }

    /** A simple hint based on the words used in the incident group. */
    private String suggest(List<Incident> group) {
        StringBuilder all = new StringBuilder();
        for (Incident i : group) {
            all.append(i.getTitle()).append(' ').append(i.getDescription()).append(' ');
        }
        String text = all.toString();
        if (TextUtil.countMatches(text, "wifi", "router", "internet", "network", "lan") > 0) {
            return "Check the access point, switch or internet link at this place.";
        }
        if (TextUtil.countMatches(text, "printer", "toner", "paper") > 0) {
            return "Check the printer hardware, driver and network connection.";
        }
        if (TextUtil.countMatches(text, "password", "login", "account") > 0) {
            return "Check the login system or the password reset process.";
        }
        if (TextUtil.countMatches(text, "projector", "monitor", "display", "screen") > 0) {
            return "Check cables and display hardware.";
        }
        return "Compare the incident descriptions to find a common cause.";
    }
}
