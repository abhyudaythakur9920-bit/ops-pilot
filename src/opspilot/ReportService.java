package opspilot;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Statistics for the administrator, and saving them to a file. */
public class ReportService {

    private IncidentDAO incidentDAO;
    private ReportWriter reportWriter;
    private RootCauseAnalyzer analyzer = new RootCauseAnalyzer();

    public ReportService(IncidentDAO incidentDAO, ReportWriter reportWriter) {
        this.incidentDAO = incidentDAO;
        this.reportWriter = reportWriter;
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        Map<String, Integer> counts = new TreeMap<>();
        for (Incident i : incidentDAO.getAll()) {
            String key = i.getStatus().name();
            counts.put(key, counts.getOrDefault(key, 0) + 1);
        }
        return counts;
    }

    public Map<String, Integer> countByPriority() throws SQLException {
        Map<String, Integer> counts = new TreeMap<>();
        for (Incident i : incidentDAO.getAll()) {
            String key = i.getPriority().name();
            counts.put(key, counts.getOrDefault(key, 0) + 1);
        }
        return counts;
    }

    public Map<String, Integer> countByCategory() throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        for (Incident i : incidentDAO.getAll()) {
            String key = i.getCategory().getLabel();
            counts.put(key, counts.getOrDefault(key, 0) + 1);
        }
        return new TreeMap<>(counts);   // sorted by name
    }

    /** Percentage of incidents that did not break their SLA. */
    public double slaCompliance() throws SQLException {
        List<Incident> all = incidentDAO.getAll();
        if (all.isEmpty()) return 100.0;
        long good = all.stream().filter(i -> !i.isSlaBreached()).count();
        return good * 100.0 / all.size();
    }

    /** Average hours to resolve, for each team. */
    public Map<String, Double> averageResolutionHours() throws SQLException {
        Map<String, Double> totalHours = new TreeMap<>();
        Map<String, Integer> counts = new HashMap<>();
        for (Incident i : incidentDAO.getAll()) {
            if (i.getResolvedAt() != null && i.getTeamName() != null) {
                double hours = Duration.between(i.getCreatedAt(), i.getResolvedAt()).toMinutes() / 60.0;
                totalHours.put(i.getTeamName(), totalHours.getOrDefault(i.getTeamName(), 0.0) + hours);
                counts.put(i.getTeamName(), counts.getOrDefault(i.getTeamName(), 0) + 1);
            }
        }
        for (String team : totalHours.keySet()) {
            totalHours.put(team, totalHours.get(team) / counts.get(team));
        }
        return totalHours;
    }

    /** The most urgent active incidents (stream: sort + limit). */
    public List<Incident> topUrgent(int limit) throws SQLException {
        return incidentDAO.getActive().stream()
                .sorted((a, b) -> b.getPriorityScore() - a.getPriorityScore())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Runs the Root Cause Analysis engine on all incidents. */
    public List<String> rootCauseAnalysis(int days, int minCount) throws SQLException {
        return analyzer.analyze(incidentDAO.getAll(), days, minCount);
    }

    /** Confirmed root causes typed by agents when they resolved incidents. */
    public Map<String, Integer> confirmedRootCauses() throws SQLException {
        Map<String, Integer> counts = new TreeMap<>();
        for (Incident i : incidentDAO.getAll()) {
            if (i.getRootCause() != null && !i.getRootCause().isEmpty()) {
                counts.put(i.getRootCause(), counts.getOrDefault(i.getRootCause(), 0) + 1);
            }
        }
        return counts;
    }

    // ------------------------------------------------------------ files

    public List<String> buildReportLines() throws SQLException {
        List<String> lines = new ArrayList<>();
        lines.add("OPSPILOT - INCIDENT SUMMARY REPORT");
        lines.add("Created: " + TextUtil.formatDate(LocalDateTime.now()));
        lines.add("--------------------------------------------");
        lines.add("Total incidents: " + incidentDAO.getAll().size());
        lines.add("");
        lines.add("By status:");
        countByStatus().forEach((k, v) -> lines.add("  " + k + ": " + v));
        lines.add("By priority:");
        countByPriority().forEach((k, v) -> lines.add("  " + k + ": " + v));
        lines.add("By category:");
        countByCategory().forEach((k, v) -> lines.add("  " + k + ": " + v));
        lines.add("");
        lines.add(String.format("SLA compliance: %.1f%%", slaCompliance()));
        lines.add("");
        lines.add("Recurring problems (last 30 days, 3 or more incidents):");
        for (String line : rootCauseAnalysis(30, 3)) {
            lines.add("  " + line);
        }
        return lines;
    }

    public String saveReport() throws OpsPilotException, SQLException {
        return reportWriter.saveReport("summary_report", buildReportLines());
    }

    public List<String> listSavedReports() {
        return reportWriter.listReports();
    }

    public List<String> readReport(String fileName) throws OpsPilotException {
        return reportWriter.readReport(fileName);
    }
}
