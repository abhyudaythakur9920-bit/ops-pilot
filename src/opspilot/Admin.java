package opspilot;


/** The administrator manages users, incidents and reports. */
public class Admin extends User {

    public Admin(int userId, String fullName, String email, String department, int teamId) {
        super(userId, fullName, email, department, teamId);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, Administrator " + getFullName() + ".";
    }
}
