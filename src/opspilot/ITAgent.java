package opspilot;


/** An IT support person who solves incidents for one team. */
public class ITAgent extends User {

    public ITAgent(int userId, String fullName, String email, String department, int teamId) {
        super(userId, fullName, email, department, teamId);
    }

    @Override
    public Role getRole() { return Role.IT_AGENT; }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + "! Your team's queue is waiting.";
    }
}
