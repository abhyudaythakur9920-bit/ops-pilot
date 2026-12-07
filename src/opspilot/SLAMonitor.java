package opspilot;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Background thread that watches the SLA deadlines (multithreading).
 * Every few seconds it asks the database for active incidents that are past their
 * deadline, marks them as breached, adds an alert, and writes logs/sla.log.
 *
 * This class also holds the list of alerts. The synchronized methods at the
 * bottom are shared between this background thread (which writes alerts) and
 * the menus running on the main thread (which read them) - that is how
 * synchronization is demonstrated in this project.
 *
 * Thread life cycle you can show in the viva:
 *   NEW (created) -> RUNNABLE (after start) -> TIMED_WAITING (sleep) -> TERMINATED (run ends)
 */
public class SLAMonitor extends Thread {

    private IncidentDAO incidentDAO;
    private ReportWriter logWriter;
    private int intervalSeconds;
    private volatile boolean running = true;
    private volatile int checks = 0;
    private volatile LocalDateTime lastCheck;

    // Shared with the main thread, so every method that touches it is synchronized.
    private List<String> alerts = new ArrayList<>();
    private int readCount = 0;

    public SLAMonitor(IncidentDAO incidentDAO, ReportWriter logWriter, int intervalSeconds) {
        super("SLA-Monitor");
        this.incidentDAO = incidentDAO;
        this.logWriter = logWriter;
        this.intervalSeconds = intervalSeconds;
    }

    @Override
    public void run() {
        logWriter.appendLog("SLA monitor started");
        while (running) {
            checkDeadlines();
            try {
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                break;   // stopMonitor() was called
            }
        }
        logWriter.appendLog("SLA monitor stopped");
    }

    private void checkDeadlines() {
        try {
            List<Incident> overdue = incidentDAO.getNewlyOverdue();
            for (Incident i : overdue) {
                incidentDAO.markBreached(i.getIncidentId());
                String message = "SLA BREACHED: " + i.getTicketNo() + " (" + i.getTitle() + ")";
                addAlert(message);
                logWriter.appendLog(message);
            }
            checks++;
            lastCheck = LocalDateTime.now();
        } catch (SQLException e) {
            logWriter.appendLog("SLA check failed: " + e.getMessage());
        }
    }

    public void stopMonitor() {
        running = false;
        interrupt();
    }

    public int getChecks() { return checks; }
    public LocalDateTime getLastCheck() { return lastCheck; }
    public int getIntervalSeconds() { return intervalSeconds; }

    // -------- shared alert list (previously a separate AlertBoard class) --------

    public synchronized void addAlert(String message) {
        alerts.add(message);
    }

    public synchronized List<String> getAlerts() {
        return new ArrayList<>(alerts);   // a copy, so the caller can loop safely
    }

    public synchronized int getUnreadCount() {
        return alerts.size() - readCount;
    }

    public synchronized void markAllRead() {
        readCount = alerts.size();
    }
}
