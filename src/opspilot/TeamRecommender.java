package opspilot;


/**
 * Chooses a support team. The category gives a first guess,
 * then keywords in the text can change it.
 */
public class TeamRecommender {

    public String recommendTeamName(Incident incident) {
        String text = incident.getTitle() + " " + incident.getDescription();

        int network = TextUtil.countMatches(text, "wifi", "internet", "router", "lan", "network", "vpn");
        int hardware = TextUtil.countMatches(text, "printer", "monitor", "keyboard", "mouse", "laptop", "projector", "toner");
        int software = TextUtil.countMatches(text, "software", "install", "license", "excel", "windows", "application");
        int security = TextUtil.countMatches(text, "password", "login", "account", "hacked", "virus", "phishing");

        // The category gives 2 extra points to its default team.
        switch (incident.getCategory()) {
            case NETWORK:  network += 2; break;
            case HARDWARE: hardware += 2; break;
            case SOFTWARE: software += 2; break;
            case SECURITY:
            case ACCOUNT:  security += 2; break;
            default:       software += 1; break;   // OTHER goes to Software Support if nothing else matches
        }

        String best = "Network Support";
        int bestScore = network;
        if (hardware > bestScore) { best = "Hardware Support"; bestScore = hardware; }
        if (software > bestScore) { best = "Software Support"; bestScore = software; }
        if (security > bestScore) { best = "Security Team"; }
        return best;
    }
}
