package opspilot;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Teams and their workload. */
public class TeamService {

    private TeamDAO teamDAO;
    private IncidentDAO incidentDAO;

    public TeamService(TeamDAO teamDAO, IncidentDAO incidentDAO) {
        this.teamDAO = teamDAO;
        this.incidentDAO = incidentDAO;
    }

    public List<Team> getAllTeams() throws SQLException {
        return teamDAO.getAllTeams();
    }

    /** Counts active incidents per team name (TreeMap keeps the names sorted). */
    public Map<String, Integer> getWorkload() throws SQLException {
        Map<String, Integer> workload = new TreeMap<>();
        for (Incident i : incidentDAO.getActive()) {
            String team = (i.getTeamName() == null) ? "No team" : i.getTeamName();
            workload.put(team, workload.getOrDefault(team, 0) + 1);
        }
        return workload;
    }
}
