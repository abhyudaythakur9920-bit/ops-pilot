package opspilot;

import java.sql.SQLException;
import java.util.List;

/** Menu for employees: report problems and follow their tickets. */
public class EmployeeMenu implements Menu {

    private AppContext ctx;
    private InputHelper input;
    private User user;
    private IncidentService service;

    public EmployeeMenu(AppContext ctx, InputHelper input, User user) {
        this.ctx = ctx;
        this.input = input;
        this.user = user;
        this.service = ctx.getIncidentService();
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Employee Menu ===");
            System.out.println("1. Report a new incident");
            System.out.println("2. My incidents");
            System.out.println("3. View incident details and history");
            System.out.println("4. Search my incidents");
            System.out.println("5. Close a resolved incident");
            System.out.println("0. Logout");
            int choice = input.readNumber("Choose an option", 0, 5);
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
            reportIncident();
        } else if (choice == 2) {
            Display.printTable(service.getMyIncidents(user.getUserId()));
        } else if (choice == 3) {
            Incident i = service.findIncident(input.readRequiredText("Ticket number or id"));
            if (i.getReportedBy() != user.getUserId()) {
                System.out.println("You can only view your own incidents.");
            } else {
                Display.printDetails(i, service.getHistory(i.getIncidentId()));
            }
        } else if (choice == 4) {
            String word = input.readRequiredText("Search word");
            Display.printTable(service.search(service.getMyIncidents(user.getUserId()), word));
        } else {
            closeIncident();
        }
    }

    private void reportIncident() throws OpsPilotException, SQLException {
        Category[] categories = Category.values();
        System.out.println("Categories:");
        for (int k = 0; k < categories.length; k++) {
            System.out.println("  " + (k + 1) + ". " + categories[k].getLabel());
        }
        Category category = categories[input.readNumber("Category number", 1, categories.length) - 1];
        String title = input.readRequiredText("Short title (example: Wi-Fi not working)");
        String description = input.readRequiredText("Describe the problem");
        String location = input.readRequiredText("Location (example: Computer Lab 2)");
        int people = input.readNumber("How many people are affected", 1, 10000);

        // Duplicate detection happens before the ticket is saved
        int duplicateOf = 0;
        List<Incident> similar = service.findPossibleDuplicates(title, description, category, location, people);
        if (!similar.isEmpty()) {
            System.out.println();
            System.out.println("Similar open incidents were found:");
            for (Incident s : similar) {
                System.out.println("  " + s.getTicketNo() + "  " + s.getTitle() + "  [" + s.getStatus() + "]");
            }
            if (input.askYesNo("Is your problem the same as " + similar.get(0).getTicketNo() + "?")) {
                duplicateOf = similar.get(0).getIncidentId();
                System.out.println("Your ticket will be linked to it.");
            }
        }

        Incident created = service.reportIncident(user, title, description, category, location, people, duplicateOf);
        System.out.println();
        System.out.println("Incident registered successfully!");
        System.out.println("Ticket number     : " + created.getTicketNo());
        System.out.println("Priority          : " + created.getPriority() + " (score " + created.getPriorityScore() + "/100)");
        System.out.println("Recommended team  : " + created.getTeamName());
        System.out.println("Resolution deadline: " + TextUtil.formatDate(created.getSlaDeadline()));
        System.out.println("How the score was calculated:");
        for (String line : service.getPriorityCalculator().explain(created)) {
            System.out.println("   " + line);
        }
    }

    private void closeIncident() throws OpsPilotException, SQLException {
        List<Incident> resolved = service.filterByStatus(service.getMyIncidents(user.getUserId()), Status.RESOLVED);
        if (resolved.isEmpty()) {
            System.out.println("You have no resolved incidents to close.");
            return;
        }
        Display.printTable(resolved);
        Incident i = service.findIncident(input.readRequiredText("Ticket number or id to close"));
        service.closeIncident(user, i.getIncidentId());
        System.out.println(i.getTicketNo() + " is now CLOSED.");
    }
}
