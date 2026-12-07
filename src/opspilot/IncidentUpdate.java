package opspilot;

import java.time.LocalDateTime;

/** One line in an incident's history (who changed what and when). */
public class IncidentUpdate {
    private int incidentId;
    private int updatedBy;
    private String updaterName;
    private String oldStatus;
    private String newStatus;
    private String note;
    private LocalDateTime updatedAt;

    public IncidentUpdate(int incidentId, int updatedBy, String oldStatus, String newStatus, String note, LocalDateTime updatedAt) {
        this.incidentId = incidentId;
        this.updatedBy = updatedBy;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.updatedAt = updatedAt;
    }

    public int getIncidentId() { return incidentId; }
    public int getUpdatedBy() { return updatedBy; }
    public String getUpdaterName() { return updaterName; }
    public void setUpdaterName(String updaterName) { this.updaterName = updaterName; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getNote() { return note; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
