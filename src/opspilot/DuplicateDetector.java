package opspilot;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Finds existing active incidents that look like a new report.
 * Score = 60% shared words + 20% same category + 20% same location.
 * A score of 50% or more counts as a possible duplicate.
 */
public class DuplicateDetector {

    public static final int LIMIT_PERCENT = 50;

    /** Returns the similarity (0-100) between a new incident and an old one. */
    public int similarity(Incident newOne, Incident oldOne) {
        Set<String> a = TextUtil.getWords(newOne.getTitle() + " " + newOne.getDescription());
        Set<String> b = TextUtil.getWords(oldOne.getTitle() + " " + oldOne.getDescription());

        // Words in common divided by all different words (Jaccard similarity)
        int common = 0;
        for (String word : a) {
            if (b.contains(word)) common++;
        }
        int allWords = a.size() + b.size() - common;
        double wordScore = (allWords == 0) ? 0 : (double) common / allWords;

        double score = 0.6 * wordScore;
        if (newOne.getCategory() == oldOne.getCategory()) score += 0.2;
        if (newOne.getLocation().trim().equalsIgnoreCase(oldOne.getLocation().trim())) score += 0.2;
        return (int) Math.round(score * 100);
    }

    /** Returns the old active incidents that are similar, most similar first. */
    public List<Incident> findDuplicates(Incident newOne, List<Incident> oldIncidents) {
        List<Incident> matches = new ArrayList<>();
        for (Incident old : oldIncidents) {
            if (old.getStatus().isActive() && similarity(newOne, old) >= LIMIT_PERCENT) {
                matches.add(old);
            }
        }
        // sort with a lambda: highest similarity first
        matches.sort((x, y) -> similarity(newOne, y) - similarity(newOne, x));
        return matches;
    }
}
