package opspilot;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Menu for IT support agents: take tickets and solve them. */
public class AgentMenu implements Menu {

    private static final String[] ROOT_CAUSES = {"Faulty network equipment", "Power outage", "Software bug",
            "Wrong configuration", "User mistake", "Expired license", "Hardware failure", "Virus or security breach", "Other"};

    private AppContext ctx;
    private InputHelper input;
    private User user;
    private IncidentService service;

    public AgentMenu(AppContext ctx, InputHelper input, User user) {
        this.ctx = ctx;
        this.input = input;
        this.user = user;
        this.service = ctx.getIncidentService();
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== IT Support Agent Menu ===");
            int alerts = ctx.getSlaMonitor().getUnreadCount();
            if (alerts > 0) {
                System.out.println("** " + alerts + " new SLA alert(s) - see option 7 **");
            }
            System.out.println("1. View my team's queue");
            System.out.println("2. Accept an incident");
            System.out.println("3. My assigned incidents");
            System.out.println("4. Update incident status");
            System.out.println("5. View incident details and history");
            System.out.println("6. SLA at-risk list");
            System.out.println("7. SLA alerts");
            System.out.println("0. Logout");
            int choice = input.readNumber("Choose an option", 0, 7);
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
        if (choice == 1) {
            if (user.getTeamId() == 0) {
                System.out.println("You are not in a team yet. Ask the administrator.");
            } else {
                System.out.println("New incidents for your team (most urgent first):");
                Display.printTable(service.getTeamQueue(user.getTeamId()));
            }
        } else if (choice == 2) {
            Incident i = service.findIncident(input.readRequiredText("Ticket number or id to accept"));
            service.acceptIncident(user, i.getIncidentId());
            System.out.println("You are now responsible for " + i.getTicketNo() + ".");
        } else if (choice == 3) {
            List<Incident> mine = new ArrayList<>();
            for (Incident i : service.getAgentIncidents(user.getUserId())) {
                if (i.getStatus().isActive()) mine.add(i);
            }
            Display.printTable(mine);
        } else if (choice == 4) {
            updateStatus();
        } else if (choice == 5) {
            Incident i = service.findIncident(input.readRequiredText("Ticket number or id"));
            Display.printDetails(i, service.getHistory(i.getIncidentId()));
        } else if (choice == 6) {
            System.out.println("Active incidents that are late or due within 60 minutes:");
            Display.printTable(service.getAtRisk());
        } else {
            showAlerts();
        }
    }

    private void updateStatus() throws OpsPilotException, SQLException {
        Incident i = service.findIncident(input.readRequiredText("Ticket number or id"));
        System.out.println(i);

        List<Status> options = new ArrayList<>();
        for (Status s : Status.values()) {
            if (i.getStatus().canMoveTo(s) && s != Status.CLOSED) options.add(s);
        }
        if (options.isEmpty()) {
            System.out.println("No status change is possible from " + i.getStatus() + ".");
            return;
        }
        for (int k = 0; k < options.size(); k++) {
            System.out.println("  " + (k + 1) + ". " + options.get(k));
        }
        Status next = options.get(input.readNumber("New status", 1, options.size()) - 1);
        String note = input.readRequiredText("Work note");

        String rootCause = null;
        if (next == Status.RESOLVED) {
            System.out.println("What was the root cause?");
            for (int k = 0; k < ROOT_CAUSES.length; k++) {
                System.out.println("  " + (k + 1) + ". " + ROOT_CAUSES[k]);
            }
            rootCause = ROOT_CAUSES[input.readNumber("Root cause", 1, ROOT_CAUSES.length) - 1];
        }
        service.changeStatus(user, i.getIncidentId(), next, note, rootCause);
        System.out.println(i.getTicketNo() + " is now " + next + ".");
    }

    private void showAlerts() {
        List<String> alerts = ctx.getSlaMonitor().getAlerts();
        if (alerts.isEmpty()) {
            System.out.println("No SLA alerts so far.");
        }
        for (String alert : alerts) {
            System.out.println(" - " + alert);
        }
        ctx.getSlaMonitor().markAllRead();
        System.out.println("(SLA monitor last check: " + TextUtil.formatDate(ctx.getSlaMonitor().getLastCheck()) + ")");
    }
}
