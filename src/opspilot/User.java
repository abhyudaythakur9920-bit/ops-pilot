package opspilot;


/** Abstract parent of Employee, ITAgent and Admin. Fields are private (encapsulation). */
public abstract class User {
    private int userId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String department;
    private int teamId;            // 0 means "no team"

    public User(int userId, String fullName, String email, String department, int teamId) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.teamId = teamId;
    }

    /** Each subclass returns its own role (polymorphism). */
    public abstract Role getRole();

    /** Each subclass shows its own welcome text (polymorphism). */
    public abstract String getWelcomeMessage();

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getDepartment() { return department; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
