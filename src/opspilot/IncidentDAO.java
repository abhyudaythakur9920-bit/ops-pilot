package opspilot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the incidents table: the main CRUD class of the project. */
public class IncidentDAO {

    // One SELECT that also brings the names of the reporter, agent and team.
    private static final String SELECT =
            "SELECT i.*, r.full_name AS reporter_name, a.full_name AS agent_name, t.team_name "
            + "FROM incidents i "
            + "JOIN users r ON i.reported_by = r.user_id "
            + "LEFT JOIN users a ON i.assigned_to = a.user_id "
            + "LEFT JOIN teams t ON i.team_id = t.team_id ";

    private Incident readRow(ResultSet rs) throws SQLException {
        Incident i = new Incident();
        i.setIncidentId(rs.getInt("incident_id"));
        i.setTicketNo(rs.getString("ticket_no"));
        i.setTitle(rs.getString("title"));
        i.setDescription(rs.getString("description"));
        i.setCategory(Category.valueOf(rs.getString("category")));
        i.setLocation(rs.getString("location"));
        i.setPeopleAffected(rs.getInt("people_affected"));
        i.setPriority(Priority.valueOf(rs.getString("priority")));
        i.setPriorityScore(rs.getInt("priority_score"));
        i.setStatus(Status.valueOf(rs.getString("status")));
        i.setReportedBy(rs.getInt("reported_by"));
        i.setReporterName(rs.getString("reporter_name"));
        i.setAssignedTo(rs.getInt("assigned_to"));
        i.setAgentName(rs.getString("agent_name"));
        i.setTeamId(rs.getInt("team_id"));
        i.setTeamName(rs.getString("team_name"));
        i.setDuplicateOf(rs.getInt("duplicate_of"));
        i.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        i.setSlaDeadline(rs.getTimestamp("sla_deadline").toLocalDateTime());
        Timestamp resolved = rs.getTimestamp("resolved_at");
        i.setResolvedAt(resolved == null ? null : resolved.toLocalDateTime());
        i.setSlaBreached(rs.getBoolean("sla_breached"));
        i.setRootCause(rs.getString("root_cause"));
        return i;
    }

    /** Runs SELECT + a WHERE text. The values go in as parameters (safe from SQL injection). */
    private List<Incident> query(String whereText, Object... values) throws SQLException {
        List<Incident> list = new ArrayList<>();
        String sql = SELECT + whereText + " ORDER BY i.created_at DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int k = 0; k < values.length; k++) {
                ps.setObject(k + 1, values[k]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readRow(rs));
                }
            }
        }
        return list;
    }

    /** Makes the next ticket number, for example INC-2026-0007. */
    public String getNextTicketNo() throws SQLException {
        String sql = "SELECT IFNULL(MAX(incident_id), 0) + 1 FROM incidents";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("INC-%d-%04d", LocalDateTime.now().getYear(), rs.getInt(1));
        }
    }

    /** CREATE */
    public int addIncident(Incident i) throws SQLException {
        String sql = "INSERT INTO incidents (ticket_no, title, description, category, location, people_affected, "
                + "priority, priority_score, status, reported_by, assigned_to, team_id, duplicate_of, "
                + "created_at, sla_deadline, resolved_at, sla_breached, root_cause) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getTicketNo());
            ps.setString(2, i.getTitle());
            ps.setString(3, i.getDescription());
            ps.setString(4, i.getCategory().name());
            ps.setString(5, i.getLocation());
            ps.setInt(6, i.getPeopleAffected());
            ps.setString(7, i.getPriority().name());
            ps.setInt(8, i.getPriorityScore());
            ps.setString(9, i.getStatus().name());
            ps.setInt(10, i.getReportedBy());
            DBConnection.setIntOrNull(ps, 11, i.getAssignedTo());
            DBConnection.setIntOrNull(ps, 12, i.getTeamId());
            DBConnection.setIntOrNull(ps, 13, i.getDuplicateOf());
            ps.setTimestamp(14, Timestamp.valueOf(i.getCreatedAt()));
            ps.setTimestamp(15, Timestamp.valueOf(i.getSlaDeadline()));
            if (i.getResolvedAt() == null) ps.setNull(16, java.sql.Types.TIMESTAMP);
            else ps.setTimestamp(16, Timestamp.valueOf(i.getResolvedAt()));
            ps.setBoolean(17, i.isSlaBreached());
            ps.setString(18, i.getRootCause());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /** READ methods */
    public Incident findById(int id) throws SQLException {
        List<Incident> list = query("WHERE i.incident_id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Incident findByTicketNo(String ticketNo) throws SQLException {
        List<Incident> list = query("WHERE i.ticket_no = ?", ticketNo);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Incident> getAll() throws SQLException {
        return query("");
    }

    public List<Incident> getByReporter(int userId) throws SQLException {
        return query("WHERE i.reported_by = ?", userId);
    }

    public List<Incident> getByAgent(int agentId) throws SQLException {
        return query("WHERE i.assigned_to = ?", agentId);
    }

    /** Incidents that are not RESOLVED or CLOSED. */
    public List<Incident> getActive() throws SQLException {
        return query("WHERE i.status NOT IN ('RESOLVED', 'CLOSED')");
    }

    /** New tickets of one team that nobody has accepted yet. */
    public List<Incident> getTeamQueue(int teamId) throws SQLException {
        return query("WHERE i.team_id = ? AND i.assigned_to IS NULL AND i.status = 'OPEN'", teamId);
    }

    /** Active incidents whose deadline has passed but are not yet flagged as breached. */
    public List<Incident> getNewlyOverdue() throws SQLException {
        return query("WHERE i.status NOT IN ('RESOLVED', 'CLOSED') AND i.sla_breached = FALSE "
                + "AND i.sla_deadline < ?", Timestamp.valueOf(LocalDateTime.now()));
    }

    /** UPDATE: saves status, agent, team, resolve time, breach flag and root cause. */
    public void updateIncident(Incident i) throws SQLException {
        String sql = "UPDATE incidents SET status = ?, assigned_to = ?, team_id = ?, resolved_at = ?, "
                + "sla_breached = ?, root_cause = ? WHERE incident_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, i.getStatus().name());
            DBConnection.setIntOrNull(ps, 2, i.getAssignedTo());
            DBConnection.setIntOrNull(ps, 3, i.getTeamId());
            if (i.getResolvedAt() == null) ps.setNull(4, java.sql.Types.TIMESTAMP);
            else ps.setTimestamp(4, Timestamp.valueOf(i.getResolvedAt()));
            ps.setBoolean(5, i.isSlaBreached());
            ps.setString(6, i.getRootCause());
            ps.setInt(7, i.getIncidentId());
            ps.executeUpdate();
        }
    }

    public void markBreached(int incidentId) throws SQLException {
        String sql = "UPDATE incidents SET sla_breached = TRUE WHERE incident_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, incidentId);
            ps.executeUpdate();
        }
    }

    /** DELETE: removes the incident and its history in one transaction. */
    public void deleteIncident(int incidentId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                runUpdate(con, "UPDATE incidents SET duplicate_of = NULL WHERE duplicate_of = ?", incidentId);
                runUpdate(con, "DELETE FROM incident_updates WHERE incident_id = ?", incidentId);
                runUpdate(con, "DELETE FROM incidents WHERE incident_id = ?", incidentId);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void runUpdate(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // -------- incident history (previously a separate UpdateDAO class) --------

    public void addUpdate(IncidentUpdate u) throws SQLException {
        String sql = "INSERT INTO incident_updates (incident_id, updated_by, old_status, new_status, note, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, u.getIncidentId());
            ps.setInt(2, u.getUpdatedBy());
            ps.setString(3, u.getOldStatus());
            ps.setString(4, u.getNewStatus());
            ps.setString(5, u.getNote());
            ps.setTimestamp(6, Timestamp.valueOf(u.getUpdatedAt()));
            ps.executeUpdate();
        }
    }

    public List<IncidentUpdate> getHistory(int incidentId) throws SQLException {
        List<IncidentUpdate> list = new ArrayList<>();
        String sql = "SELECT u.*, p.full_name FROM incident_updates u JOIN users p ON u.updated_by = p.user_id "
                + "WHERE u.incident_id = ? ORDER BY u.updated_at, u.update_id";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, incidentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IncidentUpdate u = new IncidentUpdate(rs.getInt("incident_id"), rs.getInt("updated_by"),
                            rs.getString("old_status"), rs.getString("new_status"), rs.getString("note"),
                            rs.getTimestamp("updated_at").toLocalDateTime());
                    u.setUpdaterName(rs.getString("full_name"));
                    list.add(u);
                }
            }
        }
        return list;
    }
}
