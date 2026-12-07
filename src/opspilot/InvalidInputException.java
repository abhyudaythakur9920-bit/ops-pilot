package opspilot;

/** Custom exception: InvalidInputException. */
public class InvalidInputException extends OpsPilotException {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
