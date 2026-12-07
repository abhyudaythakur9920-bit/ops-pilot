package opspilot;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

/** Small text helpers used by the logic classes and the menus. */
public class TextUtil {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    // Words that carry no meaning for comparing problems.
    private static final String[] IGNORE = {"the", "and", "for", "are", "was", "not", "has", "have", "with",
            "this", "that", "from", "can", "cannot", "working", "issue", "problem", "unable", "when", "very",
            "all", "our", "you", "its", "but", "any", "get", "keeps"};

    /** Splits a text into a set of lower-case words (3+ letters, ignoring common words). */
    public static Set<String> getWords(String text) {
        Set<String> words = new HashSet<>();
        if (text == null) return words;
        String clean = text.toLowerCase().replace("wi-fi", "wifi");
        for (String word : clean.split("[^a-z0-9]+")) {
            if (word.length() >= 3 && !isIgnored(word)) {
                words.add(word);
            }
        }
        return words;
    }

    private static boolean isIgnored(String word) {
        for (String ignored : IGNORE) {
            if (ignored.equals(word)) return true;
        }
        return false;
    }

    /** Counts how many of the given phrases appear inside the text. */
    public static int countMatches(String text, String... phrases) {
        String lower = (text == null) ? "" : text.toLowerCase().replace("wi-fi", "wifi");
        int count = 0;
        for (String phrase : phrases) {
            if (lower.contains(phrase)) count++;
        }
        return count;
    }

    public static String shorten(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + "~";
    }

    public static String formatDate(LocalDateTime time) {
        return time == null ? "-" : time.format(FORMAT);
    }
}
