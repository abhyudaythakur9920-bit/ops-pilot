package opspilot;

/** The life cycle of an incident: OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED. */
public enum Status {
    OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED;

    /** An incident is active while it is not resolved or closed. */
    public boolean isActive() {
        return this != RESOLVED && this != CLOSED;
    }

    /** Checks if moving from this status to the next one is allowed. */
    public boolean canMoveTo(Status next) {
        if (this == OPEN) return next == ASSIGNED || next == IN_PROGRESS;
        if (this == ASSIGNED) return next == IN_PROGRESS || next == RESOLVED;
        if (this == IN_PROGRESS) return next == RESOLVED || next == ASSIGNED;
        if (this == RESOLVED) return next == CLOSED || next == IN_PROGRESS;
        return false;   // CLOSED is final
    }
}
