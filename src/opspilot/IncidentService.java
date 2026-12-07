package opspilot;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** The rules of the incident life cycle: report, assign, work on, resolve, close. */
public class IncidentService {

    private IncidentDAO incidentDAO;
    private TeamDAO teamDAO;
    private UserDAO userDAO;

    private PriorityCalculator priorityCalculator = new PriorityCalculator();
    private DuplicateDetector duplicateDetector = new DuplicateDetector();
    private TeamRecommender teamRecommender = new TeamRecommender();

    public IncidentService(IncidentDAO incidentDAO, TeamDAO teamDAO, UserDAO userDAO) {
        this.incidentDAO = incidentDAO;
        this.teamDAO = teamDAO;
        this.userDAO = userDAO;
    }

    public PriorityCalculator getPriorityCalculator() { return priorityCalculator; }

    // ------------------------------------------------------------ reporting

    /** Builds an incident object from the typed values (not saved yet). */
    private Incident buildIncident(String title, String description, Category category, String location, int people)
            throws OpsPilotException {
        Incident i = new Incident();
        i.setTitle(Validator.checkText(title, "Title", 5, 120));
        i.setDescription(Validator.checkText(description, "Description", 10, 1000));
        i.setLocation(Validator.checkText(location, "Location", 2, 80));
        Validator.checkRange(people, "People affected", 1, 10000);
        i.setPeopleAffected(people);
        i.setCategory(category);
        return i;
    }

    /** Looks for similar active incidents of the last 48 hours. */
    public List<Incident> findPossibleDuplicates(String title, String description, Category category,
                                                 String location, int people) throws OpsPilotException, SQLException {
        Incident draft = buildIncident(title, description, category, location, people);
        List<Incident> recent = incidentDAO.getActive().stream()
                .filter(i -> i.getCreatedAt().isAfter(LocalDateTime.now().minusHours(48)))
                .collect(Collectors.toList());
        return duplicateDetector.findDuplicates(draft, recent);
    }

    public Incident reportIncident(User reporter, String title, String description, Category category,
                                   String location, int people, int duplicateOf) throws OpsPilotException, SQLException {
        return reportIncidentAt(reporter, title, description, category, location, people, duplicateOf, LocalDateTime.now());
    }

    /** The full reporting steps. The created time is a parameter so demo data can use old dates. */
    public Incident reportIncidentAt(User reporter, String title, String description, Category category,
                                     String location, int people, int duplicateOf, LocalDateTime createdAt)
            throws OpsPilotException, SQLException {
        Incident incident = buildIncident(title, description, category, location, people);
        incident.setReportedBy(reporter.getUserId());
        incident.setReporterName(reporter.getFullName());
        incident.setCreatedAt(createdAt);
        incident.setDuplicateOf(duplicateOf);

        // Step 1: priority
        int score = priorityCalculator.calculateScore(incident);
        incident.setPriorityScore(score);
        incident.setPriority(priorityCalculator.getPriority(score));

        // Step 2: SLA deadline (critical problems get half the time, high get three quarters)
        double hours = category.getSlaHours();
        if (incident.getPriority() == Priority.CRITICAL) hours = hours * 0.5;
        else if (incident.getPriority() == Priority.HIGH) hours = hours * 0.75;
        incident.setSlaDeadline(createdAt.plusMinutes(Math.round(hours * 60)));

        // Step 3: recommended team
        String teamName = teamRecommender.recommendTeamName(incident);
        incident.setTeamName(teamName);
        incident.setTeamId(teamDAO.findIdByName(teamName));

        // Step 4: save and write history
        incident.setTicketNo(incidentDAO.getNextTicketNo());
        incident.setIncidentId(incidentDAO.addIncident(incident));
        addHistory(incident.getIncidentId(), reporter.getUserId(), null, Status.OPEN,
                "Incident reported. Priority " + incident.getPriority() + ", recommended team " + teamName, createdAt);
        return incident;
    }

    // ------------------------------------------------------------ reading

    public Incident findIncident(String reference) throws OpsPilotException, SQLException {
        String ref = reference.trim().toUpperCase();
        Incident incident;
        if (ref.matches("\\d+")) {
            incident = incidentDAO.findById(Integer.parseInt(ref));
        } else {
            incident = incidentDAO.findByTicketNo(ref);
        }
        if (incident == null) {
            throw new IncidentNotFoundException("No incident found for '" + reference + "'.");
        }
        return incident;
    }

    public List<Incident> getMyIncidents(int userId) throws SQLException {
        return incidentDAO.getByReporter(userId);
    }

    public List<Incident> getAgentIncidents(int agentId) throws SQLException {
        return incidentDAO.getByAgent(agentId);
    }

    /** The team queue, most urgent first (sorted with a lambda). */
    public List<Incident> getTeamQueue(int teamId) throws SQLException {
        List<Incident> queue = incidentDAO.getTeamQueue(teamId);
        queue.sort((a, b) -> b.getPriorityScore() - a.getPriorityScore());
        return queue;
    }

    public List<Incident> getAll() throws SQLException {
        return incidentDAO.getAll();
    }

    public List<IncidentUpdate> getHistory(int incidentId) throws SQLException {
        return incidentDAO.getHistory(incidentId);
    }

    /** Search by a word in title, description, location or ticket number (stream + lambda). */
    public List<Incident> search(List<Incident> list, String word) {
        String w = word.trim().toLowerCase();
        return list.stream()
                .filter(i -> i.getTitle().toLowerCase().contains(w)
                        || i.getDescription().toLowerCase().contains(w)
                        || i.getLocation().toLowerCase().contains(w)
                        || i.getTicketNo().toLowerCase().contains(w))
                .collect(Collectors.toList());
    }

    public List<Incident> filterByStatus(List<Incident> list, Status status) {
        return list.stream().filter(i -> i.getStatus() == status).collect(Collectors.toList());
    }

    /** Active incidents that are overdue or due in the next 60 minutes. */
    public List<Incident> getAtRisk() throws SQLException {
        LocalDateTime limit = LocalDateTime.now().plusMinutes(60);
        return incidentDAO.getActive().stream()
                .filter(i -> i.getSlaDeadline().isBefore(limit))
                .sorted((a, b) -> a.getSlaDeadline().compareTo(b.getSlaDeadline()))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------ working on incidents

    /** An agent takes a ticket of his own team. */
    public void acceptIncident(User agent, int incidentId) throws OpsPilotException, SQLException {
        Incident i = findIncident(String.valueOf(incidentId));
        if (i.getAssignedTo() != 0) {
            throw new InvalidInputException("This incident is already assigned to " + i.getAgentName() + ".");
        }
        if (!i.getStatus().isActive()) {
            throw new InvalidInputException("This incident is already " + i.getStatus() + ".");
        }
        if (agent.getTeamId() != i.getTeamId()) {
            throw new AuthException("This incident belongs to another team.");
        }
        Status old = i.getStatus();
        i.setAssignedTo(agent.getUserId());
        i.setStatus(Status.ASSIGNED);
        incidentDAO.updateIncident(i);
        addHistory(incidentId, agent.getUserId(), old, Status.ASSIGNED, "Accepted by " + agent.getFullName(), LocalDateTime.now());
    }

    /** Changes the status. Only the assigned agent or an admin may do this. */
    public void changeStatus(User user, int incidentId, Status newStatus, String note, String rootCause)
            throws OpsPilotException, SQLException {
        Incident i = findIncident(String.valueOf(incidentId));
        boolean isOwner = i.getAssignedTo() == user.getUserId();
        if (!isOwner && user.getRole() != Role.ADMIN) {
            throw new AuthException("Only the assigned agent or an administrator can update this incident.");
        }
        String cleanNote = Validator.checkText(note, "Note", 3, 500);
        Status old = i.getStatus();
        if (!old.canMoveTo(newStatus)) {
            throw new InvalidInputException("Cannot change status from " + old + " to " + newStatus + ".");
        }
        if (newStatus == Status.ASSIGNED && i.getAssignedTo() == 0) {
            throw new InvalidInputException("Assign the incident to an agent first.");
        }

        i.setStatus(newStatus);
        if (newStatus == Status.RESOLVED) {
            i.setResolvedAt(LocalDateTime.now());
            i.setRootCause(rootCause);
            if (LocalDateTime.now().isAfter(i.getSlaDeadline())) {
                i.setSlaBreached(true);
            }
        } else if (newStatus == Status.IN_PROGRESS) {
            i.setResolvedAt(null);
        }
        incidentDAO.updateIncident(i);
        addHistory(incidentId, user.getUserId(), old, newStatus, cleanNote, LocalDateTime.now());
    }

    /** The person who reported the problem (or an admin) closes a RESOLVED incident. */
    public void closeIncident(User user, int incidentId) throws OpsPilotException, SQLException {
        Incident i = findIncident(String.valueOf(incidentId));
        if (i.getReportedBy() != user.getUserId() && user.getRole() != Role.ADMIN) {
            throw new AuthException("Only the reporter or an administrator can close this incident.");
        }
        if (!i.getStatus().canMoveTo(Status.CLOSED)) {
            throw new InvalidInputException("Only RESOLVED incidents can be closed. This one is " + i.getStatus() + ".");
        }
        Status old = i.getStatus();
        i.setStatus(Status.CLOSED);
        incidentDAO.updateIncident(i);
        addHistory(incidentId, user.getUserId(), old, Status.CLOSED, "Closed by " + user.getFullName(), LocalDateTime.now());
    }

    /** The admin gives an incident to a chosen agent. */
    public void assignIncident(User admin, int incidentId, int agentId) throws OpsPilotException, SQLException {
        if (admin.getRole() != Role.ADMIN) {
            throw new AuthException("Administrator access required.");
        }
        Incident i = findIncident(String.valueOf(incidentId));
        if (!i.getStatus().isActive()) {
            throw new InvalidInputException("This incident is already " + i.getStatus() + ".");
        }
        User agent = userDAO.findById(agentId);
        if (agent == null || agent.getRole() != Role.IT_AGENT) {
            throw new InvalidInputException("User " + agentId + " is not an IT agent.");
        }
        Status old = i.getStatus();
        i.setAssignedTo(agent.getUserId());
        if (agent.getTeamId() != 0) {
            i.setTeamId(agent.getTeamId());
        }
        if (old == Status.OPEN) {
            i.setStatus(Status.ASSIGNED);
        }
        incidentDAO.updateIncident(i);
        addHistory(incidentId, admin.getUserId(), old, i.getStatus(), "Assigned to " + agent.getFullName() + " by administrator", LocalDateTime.now());
    }

    public void deleteIncident(User admin, int incidentId) throws OpsPilotException, SQLException {
        if (admin.getRole() != Role.ADMIN) {
            throw new AuthException("Administrator access required.");
        }
        findIncident(String.valueOf(incidentId));   // throws if it does not exist
        incidentDAO.deleteIncident(incidentId);
    }

    private void addHistory(int incidentId, int userId, Status old, Status next, String note, LocalDateTime time)
            throws SQLException {
        String oldText = (old == null) ? null : old.name();
        incidentDAO.addUpdate(new IncidentUpdate(incidentId, userId, oldText, next.name(), note, time));
    }
}
