package opspilot;

import java.sql.SQLException;
import java.time.LocalDateTime;

/** Adds sample users and incidents so every feature can be shown quickly. */
public class DemoData {

    public static final String DEMO_PASSWORD = "Demo@1234";

    private AuthService authService;
    private IncidentService incidentService;
    private TeamDAO teamDAO;
    private UserDAO userDAO;

    public DemoData(AuthService authService, IncidentService incidentService, TeamDAO teamDAO, UserDAO userDAO) {
        this.authService = authService;
        this.incidentService = incidentService;
        this.teamDAO = teamDAO;
        this.userDAO = userDAO;
    }

    /** Returns the number of incidents created, or 0 if the demo data already exists. */
    public int load() throws OpsPilotException, SQLException {
        if (userDAO.findByEmail("student1@opspilot.com") != null) {
            return 0;
        }
        User s1 = authService.createUser(Role.EMPLOYEE, "Asha Verma", "student1@opspilot.com", DEMO_PASSWORD, "Computer Science", 0);
        User s2 = authService.createUser(Role.EMPLOYEE, "Ravi Kumar", "student2@opspilot.com", DEMO_PASSWORD, "Electronics", 0);
        authService.createUser(Role.IT_AGENT, "Neha Network", "agent.network@opspilot.com", DEMO_PASSWORD, "IT Department", teamDAO.findIdByName("Network Support"));
        authService.createUser(Role.IT_AGENT, "Hari Hardware", "agent.hardware@opspilot.com", DEMO_PASSWORD, "IT Department", teamDAO.findIdByName("Hardware Support"));
        authService.createUser(Role.IT_AGENT, "Sana Software", "agent.software@opspilot.com", DEMO_PASSWORD, "IT Department", teamDAO.findIdByName("Software Support"));
        authService.createUser(Role.IT_AGENT, "Sam Security", "agent.security@opspilot.com", DEMO_PASSWORD, "IT Department", teamDAO.findIdByName("Security Team"));

        LocalDateTime now = LocalDateTime.now();
        int count = 0;

        // The same Wi-Fi problem in Computer Lab 2, reported five times in ten days
        String[] titles = {"Wi-Fi not working in lab", "WiFi down in computer lab", "Internet very slow in lab",
                "Wi-Fi keeps disconnecting in lab", "No internet in computer lab"};
        int[] daysAgo = {10, 8, 5, 3, 1};
        for (int k = 0; k < titles.length; k++) {
            User reporter = (k % 2 == 0) ? s1 : s2;
            incidentService.reportIncidentAt(reporter, titles[k],
                    "Students cannot connect to the wifi router during practical sessions.",
                    Category.NETWORK, "Computer Lab 2", 20 + k * 5, 0, now.minusDays(daysAgo[k]));
            count++;
        }

        // The library printer problem, three times
        for (int k = 0; k < 3; k++) {
            incidentService.reportIncidentAt(s1, "Printer jammed in library",
                    "The library printer shows a paper jam error and prints blank pages.",
                    Category.HARDWARE, "Library", 3 + k, 0, now.minusDays(6 - 2 * k));
            count++;
        }

        incidentService.reportIncidentAt(s2, "Cannot login to student portal",
                "Password reset email never arrives, so I am unable to login.",
                Category.ACCOUNT, "Hostel Block B", 1, 0, now.minusDays(2));
        count++;

        // A critical incident that is already late (the SLA thread will raise an alert)
        incidentService.reportIncidentAt(s1, "Server room network switch down",
                "The main switch in the server room is down and the whole campus lost internet. Outage affects everyone.",
                Category.NETWORK, "Server Room", 300, 0, now.minusHours(10));
        count++;

        incidentService.reportIncidentAt(s2, "Excel license expired",
                "Microsoft Excel says the license expired when opening any file.",
                Category.SOFTWARE, "Accounts Office", 4, 0, now.minusMinutes(30));
        count++;
        return count;
    }
}
