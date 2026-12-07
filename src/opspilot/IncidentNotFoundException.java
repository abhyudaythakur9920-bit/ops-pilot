package opspilot;

/** Custom exception: IncidentNotFoundException. */
public class IncidentNotFoundException extends OpsPilotException {
    private static final long serialVersionUID = 1L;

    public IncidentNotFoundException(String message) {
        super(message);
    }
}
