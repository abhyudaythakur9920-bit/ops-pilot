package opspilot;

/** Custom exception: AuthException. */
public class AuthException extends OpsPilotException {
    private static final long serialVersionUID = 1L;

    public AuthException(String message) {
        super(message);
    }
}
