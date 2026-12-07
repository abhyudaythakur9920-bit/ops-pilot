package opspilot;

/** Parent of all our own exceptions (inheritance). */
public class OpsPilotException extends Exception {
    private static final long serialVersionUID = 1L;

    public OpsPilotException(String message) {
        super(message);
    }
}
