package opspilot;

/** A support team such as Network Support. */
public class Team {
    private int teamId;
    private String teamName;
    private String description;

    public Team(int teamId, String teamName, String description) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.description = description;
    }

    public int getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getDescription() { return description; }
}
