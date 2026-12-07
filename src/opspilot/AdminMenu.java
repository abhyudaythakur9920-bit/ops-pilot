package opspilot;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Menu for the administrator: users, teams, incidents, root cause analysis and reports. */
public class AdminMenu implements Menu {

    private AppContext ctx;
    private InputHelper input;
    private User user;
    private IncidentService service;
    private ReportService reports;

    public AdminMenu(AppContext ctx, InputHelper input, User user) {
        this.ctx = ctx;
        this.input = input;
        this.user = user;
        this.service = ctx.getIncidentService();
        this.reports = ctx.getReportService();
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Administrator Menu ===");
            int alerts = ctx.getSlaMonitor().getUnreadCount();
            if (alerts > 0) {
                System.out.println("** " + alerts + " new SLA alert(s) - see option 11 **");
            }
            System.out.println("1.  View all incidents");
            System.out.println("2.  Assign an incident to an agent");
            System.out.println("3.  Delete an incident");
            System.out.println("4.  View all users");
            System.out.println("5.  Add an IT agent");
            System.out.println("6.  Teams and workload");
            System.out.println("7.  Root cause analysis (recurring problems)");
            System.out.println("8.  Reports and statistics");
            System.out.println("9.  Save report to a file");
            System.out.println("10. Read saved reports");
            System.out.println("11. SLA monitor and alerts");
            System.out.println("12. Load demo data");
            System.out.println("0.  Logout");
            int choice = input.readNumber("Choose an option", 0, 12);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            System.out.println();
            try {
                handle(choice);
            } catch (OpsPilotException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
            input.pause();
        }
    }

    private void handle(int choice) throws OpsPilotException, SQLException {
        switch (choice) {
            case 1: viewAllIncidents(); break;
            case 2: assignIncident(); break;
            case 3: deleteIncident(); break;
            case 4: printUsers(ctx.getAuthService().getAllUsers()); break;
            case 5: addAgent(); break;
            case 6: showTeams(); break;
            case 7: rootCauseAnalysis(); break;
            case 8: showStatistics(); break;
            case 9: System.out.println("Report saved to: " + reports.saveReport()); break;
            case 10: readReports(); break;
            case 11: showSlaMonitor(); break;
            default: loadDemo(); break;
        }
    }

    private void viewAllIncidents() throws OpsPilotException, SQLException {
        System.out.println("1. All incidents   2. Search by word");
        int c = input.readNumber("Choice", 1, 2);
        List<Incident> all = service.getAll();
        if (c == 1) {
            Display.printTable(all);
            if (!all.isEmpty() && input.askYesNo("Open the details of one incident?")) {
                Incident i = service.findIncident(input.readRequiredText("Ticket number or id"));
                Display.printDetails(i, service.getHistory(i.getIncidentId()));
            }
        } else {
            Display.printTable(service.search(all, input.readRequiredText("Search word")));
        }
    }

    private void assignIncident() throws OpsPilotException, SQLException {
        Incident i = service.findIncident(input.readRequiredText("Ticket number or id"));
        printUsers(ctx.getAuthService().getAgents());
        int agentId = input.readNumber("Agent user id", 1, Integer.MAX_VALUE);
        service.assignIncident(user, i.getIncidentId(), agentId);
        System.out.println(i.getTicketNo() + " has been assigned.");
    }

    private void deleteIncident() throws OpsPilotException, SQLException {
        Incident i = service.findIncident(input.readRequiredText("Ticket number or id to delete"));
        if (input.askYesNo("Delete " + i.getTicketNo() + " and its history for ever?")) {
            service.deleteIncident(user, i.getIncidentId());
            System.out.println("Deleted.");
        }
    }

    private void printUsers(List<User> users) {
        System.out.printf("%-4s %-22s %-32s %-10s %s%n", "Id", "Name", "Email", "Role", "Team id");
        for (User u : users) {
            System.out.printf("%-4d %-22s %-32s %-10s %s%n", u.getUserId(), TextUtil.shorten(u.getFullName(), 22),
                    u.getEmail(), u.getRole(), u.getTeamId() == 0 ? "-" : String.valueOf(u.getTeamId()));
        }
    }

    private void addAgent() throws OpsPilotException, SQLException {
        for (Team t : ctx.getTeamService().getAllTeams()) {
            System.out.println("  " + t.getTeamId() + ". " + t.getTeamName());
        }
        String name = input.readRequiredText("Agent name");
        String email = input.readRequiredText("Agent email");
        String password = input.readRequiredText("Temporary password (8+ characters, letter and digit)");
        int teamId = input.readNumber("Team id", 1, Integer.MAX_VALUE);
        ctx.getAuthService().createUser(Role.IT_AGENT, name, email, password, "IT Department", teamId);
        System.out.println("IT agent created.");
    }

    private void showTeams() throws SQLException {
        Map<String, Integer> workload = ctx.getTeamService().getWorkload();
        for (Team t : ctx.getTeamService().getAllTeams()) {
            System.out.println(t.getTeamId() + ". " + t.getTeamName() + " - " + t.getDescription());
            System.out.println("     active incidents: " + workload.getOrDefault(t.getTeamName(), 0));
        }
    }

    private void rootCauseAnalysis() throws SQLException {
        int days = input.readNumber("Look back how many days (1-365)", 1, 365);
        int minCount = input.readNumber("Minimum incidents to call it recurring (2-20)", 2, 20);
        System.out.println();
        System.out.println("ROOT CAUSE ANALYSIS - last " + days + " days");
        System.out.println("----------------------------------------------------------------");
        for (String line : reports.rootCauseAnalysis(days, minCount)) {
            System.out.println(line);
        }
        System.out.println();
        System.out.println("Root causes confirmed by agents:");
        Map<String, Integer> confirmed = reports.confirmedRootCauses();
        if (confirmed.isEmpty()) {
            System.out.println("  none yet");
        }
        for (Map.Entry<String, Integer> e : confirmed.entrySet()) {
            System.out.println("  " + e.getValue() + " x " + e.getKey());
        }
    }

    private void showStatistics() throws SQLException {
        System.out.println("INCIDENTS BY STATUS");
        reports.countByStatus().forEach((k, v) -> System.out.println("  " + k + ": " + v));
        System.out.println("INCIDENTS BY PRIORITY");
        reports.countByPriority().forEach((k, v) -> System.out.println("  " + k + ": " + v));
        System.out.println("INCIDENTS BY CATEGORY");
        reports.countByCategory().forEach((k, v) -> System.out.println("  " + k + ": " + v));
        System.out.printf("SLA COMPLIANCE: %.1f%%%n", reports.slaCompliance());
        System.out.println("AVERAGE HOURS TO RESOLVE, PER TEAM");
        Map<String, Double> averages = reports.averageResolutionHours();
        if (averages.isEmpty()) {
            System.out.println("  no resolved incidents yet");
        }
        averages.forEach((k, v) -> System.out.printf("  %s: %.1f%n", k, v));
        System.out.println("TOP 5 MOST URGENT ACTIVE INCIDENTS");
        Display.printTable(reports.topUrgent(5));
    }

    private void readReports() throws OpsPilotException {
        List<String> files = reports.listSavedReports();
        if (files.isEmpty()) {
            System.out.println("No saved reports yet. Use option 9 first.");
            return;
        }
        for (int k = 0; k < files.size(); k++) {
            System.out.println("  " + (k + 1) + ". " + files.get(k));
        }
        int choice = input.readNumber("Open which file (0 = none)", 0, files.size());
        if (choice > 0) {
            for (String line : reports.readReport(files.get(choice - 1))) {
                System.out.println(line);
            }
        }
    }

    private void showSlaMonitor() {
        SLAMonitor monitor = ctx.getSlaMonitor();
        System.out.println("SLA MONITOR (background thread)");
        System.out.println("  Thread name : " + monitor.getName());
        System.out.println("  Thread state: " + monitor.getState());
        System.out.println("  Checks every: " + monitor.getIntervalSeconds() + " seconds");
        System.out.println("  Checks done : " + monitor.getChecks());
        System.out.println("  Last check  : " + TextUtil.formatDate(monitor.getLastCheck()));
        List<String> alerts = ctx.getSlaMonitor().getAlerts();
        System.out.println("ALERTS (" + alerts.size() + ")");
        for (String alert : alerts) {
            System.out.println("  - " + alert);
        }
        ctx.getSlaMonitor().markAllRead();
        System.out.println("Alerts are also saved in logs/sla.log");
    }

    private void loadDemo() throws OpsPilotException, SQLException {
        int count = ctx.getDemoData().load();
        if (count == 0) {
            System.out.println("Demo data is already loaded.");
        } else {
            System.out.println(count + " demo incidents created.");
            System.out.println("Demo logins (password Demo@1234): student1@opspilot.com, agent.network@opspilot.com");
            System.out.println("Wait up to 15 seconds, then open option 11 to see the SLA alert.");
        }
    }
}
