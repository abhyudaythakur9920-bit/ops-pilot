package opspilot;

import java.sql.SQLException;
import java.util.List;

/** Registration and login. */
public class AuthService {

    public static final String ADMIN_EMAIL = "admin@opspilot.com";
    public static final String ADMIN_PASSWORD = "Admin@123";

    private UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /** Creates a user of any role. Checks all input first. */
    public User createUser(Role role, String name, String email, String password, String department, int teamId)
            throws OpsPilotException, SQLException {
        String cleanName = Validator.checkText(name, "Name", 2, 80);
        String cleanEmail = Validator.checkEmail(email);
        Validator.checkPassword(password);
        String cleanDept = Validator.checkText(department, "Department", 2, 60);

        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new InvalidInputException("This email is already registered.");
        }

        User user;
        if (role == Role.EMPLOYEE) {
            user = new Employee(0, cleanName, cleanEmail, cleanDept, 0);
        } else if (role == Role.IT_AGENT) {
            user = new ITAgent(0, cleanName, cleanEmail, cleanDept, teamId);
        } else {
            user = new Admin(0, cleanName, cleanEmail, cleanDept, 0);
        }
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setUserId(userDAO.addUser(user));
        return user;
    }

    /** Employees register themselves. */
    public User register(String name, String email, String password, String department)
            throws OpsPilotException, SQLException {
        return createUser(Role.EMPLOYEE, name, email, password, department, 0);
    }

    public User login(String email, String password) throws OpsPilotException, SQLException {
        User user = userDAO.findByEmail(email.trim().toLowerCase());
        // Same message for "unknown email" and "wrong password" (safer)
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new AuthException("Wrong email or password.");
        }
        return user;
    }

    /** Creates the first admin account if the database has no admin yet. */
    public boolean createDefaultAdminIfMissing() throws OpsPilotException, SQLException {
        List<User> admins = userDAO.getUsersByRole(Role.ADMIN);
        if (!admins.isEmpty()) return false;
        createUser(Role.ADMIN, "System Admin", ADMIN_EMAIL, ADMIN_PASSWORD, "IT Department", 0);
        return true;
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    public List<User> getAgents() throws SQLException {
        return userDAO.getUsersByRole(Role.IT_AGENT);
    }
}
