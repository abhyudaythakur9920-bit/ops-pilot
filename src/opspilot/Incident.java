package opspilot;

import java.time.LocalDateTime;

/** An IT problem ticket. */
public class Incident {
    private int incidentId;
    private String ticketNo;
    private String title;
    private String description;
    private Category category;
    private String location;
    private int peopleAffected = 1;
    private Priority priority = Priority.LOW;
    private int priorityScore;
    private Status status = Status.OPEN;
    private int reportedBy;
    private String reporterName;
    private int assignedTo;            // 0 = nobody yet
    private String agentName;
    private int teamId;                // 0 = no team
    private String teamName;
    private int duplicateOf;           // 0 = not a duplicate
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime slaDeadline;
    private LocalDateTime resolvedAt;
    private boolean slaBreached;
    private String rootCause;

    /** True if the incident is still active and its deadline has passed. */
    public boolean isOverdue() {
        return status.isActive() && slaDeadline != null && LocalDateTime.now().isAfter(slaDeadline);
    }

    public int getIncidentId() { return incidentId; }
    public void setIncidentId(int incidentId) { this.incidentId = incidentId; }
    public String getTicketNo() { return ticketNo; }
    public void setTicketNo(String ticketNo) { this.ticketNo = ticketNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getPeopleAffected() { return peopleAffected; }
    public void setPeopleAffected(int peopleAffected) { this.peopleAffected = peopleAffected; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public int getPriorityScore() { return priorityScore; }
    public void setPriorityScore(int priorityScore) { this.priorityScore = priorityScore; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getReportedBy() { return reportedBy; }
    public void setReportedBy(int reportedBy) { this.reportedBy = reportedBy; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public int getAssignedTo() { return assignedTo; }
    public void setAssignedTo(int assignedTo) { this.assignedTo = assignedTo; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public int getDuplicateOf() { return duplicateOf; }
    public void setDuplicateOf(int duplicateOf) { this.duplicateOf = duplicateOf; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getSlaDeadline() { return slaDeadline; }
    public void setSlaDeadline(LocalDateTime slaDeadline) { this.slaDeadline = slaDeadline; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public boolean isSlaBreached() { return slaBreached; }
    public void setSlaBreached(boolean slaBreached) { this.slaBreached = slaBreached; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }

    @Override
    public String toString() {
        return ticketNo + " - " + title + " [" + priority + ", " + status + "]";
    }
}
