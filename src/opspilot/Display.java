package opspilot;

import java.util.List;

/** Prints incidents in a readable way. Used by all menus. */
public class Display {

    public static void printTable(List<Incident> list) {
        if (list.isEmpty()) {
            System.out.println("No incidents found.");
            return;
        }
        System.out.printf("%-14s %-30s %-9s %-12s %-16s %-14s %s%n",
                "Ticket", "Title", "Priority", "Status", "Team", "Agent", "Due");
        System.out.println("-".repeat(115));
        for (Incident i : list) {
            String due = TextUtil.formatDate(i.getSlaDeadline()) + (i.isSlaBreached() ? " !" : "");
            System.out.printf("%-14s %-30s %-9s %-12s %-16s %-14s %s%n",
                    i.getTicketNo(), TextUtil.shorten(i.getTitle(), 30), i.getPriority(), i.getStatus(),
                    TextUtil.shorten(i.getTeamName(), 16), TextUtil.shorten(i.getAgentName(), 14), due);
        }
        System.out.println(list.size() + " incident(s).  '!' means the SLA deadline was missed.");
    }

    public static void printDetails(Incident i, List<IncidentUpdate> history) {
        System.out.println("Ticket:       " + i.getTicketNo() + "  (id " + i.getIncidentId() + ")");
        System.out.println("Title:        " + i.getTitle());
        System.out.println("Description:  " + i.getDescription());
        System.out.println("Category:     " + i.getCategory().getLabel() + "     Location: " + i.getLocation());
        System.out.println("Reported by:  " + i.getReporterName() + "     People affected: " + i.getPeopleAffected());
        System.out.println("Priority:     " + i.getPriority() + " (score " + i.getPriorityScore() + "/100)");
        System.out.println("Status:       " + i.getStatus());
        System.out.println("Team / Agent: " + (i.getTeamName() == null ? "-" : i.getTeamName()) + " / "
                + (i.getAgentName() == null ? "not accepted yet" : i.getAgentName()));
        System.out.println("Created:      " + TextUtil.formatDate(i.getCreatedAt()));
        String warning = i.isSlaBreached() ? "   ** SLA BREACHED **" : (i.isOverdue() ? "   ** OVERDUE **" : "");
        System.out.println("Deadline:     " + TextUtil.formatDate(i.getSlaDeadline()) + warning);
        if (i.getResolvedAt() != null) System.out.println("Resolved:     " + TextUtil.formatDate(i.getResolvedAt()));
        if (i.getRootCause() != null) System.out.println("Root cause:   " + i.getRootCause());
        if (i.getDuplicateOf() != 0) System.out.println("Possible duplicate of incident id " + i.getDuplicateOf());
        System.out.println("--- History ---");
        for (IncidentUpdate u : history) {
            String change = (u.getOldStatus() == null ? "" : u.getOldStatus() + " -> ") + u.getNewStatus();
            System.out.println(TextUtil.formatDate(u.getUpdatedAt()) + "  " + change + "  by " + u.getUpdaterName() + ": " + u.getNote());
        }
    }
}
