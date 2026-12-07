package opspilot;


/** A person who reports IT problems. */
public class Employee extends User {

    public Employee(int userId, String fullName, String email, String department, int teamId) {
        super(userId, fullName, email, department, teamId);
    }

    @Override
    public Role getRole() { return Role.EMPLOYEE; }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + "! Report a problem or track your tickets.";
    }
}
