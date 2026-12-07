package opspilot;


/** Checks user input. Every method throws InvalidInputException when something is wrong. */
public class Validator {

    /** Checks the length of a text and returns it without extra spaces. */
    public static String checkText(String text, String fieldName, int min, int max) throws InvalidInputException {
        String value = (text == null) ? "" : text.trim();
        if (value.length() < min || value.length() > max) {
            throw new InvalidInputException(fieldName + " must be between " + min + " and " + max + " characters.");
        }
        return value;
    }

    public static String checkEmail(String email) throws InvalidInputException {
        String value = (email == null) ? "" : email.trim().toLowerCase();
        boolean ok = value.matches("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$");
        if (!ok) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
        return value;
    }

    /** A password needs at least 8 characters, one letter and one digit. */
    public static void checkPassword(String password) throws InvalidInputException {
        boolean hasLetter = false;
        boolean hasDigit = false;
        if (password != null) {
            for (char c : password.toCharArray()) {
                if (Character.isLetter(c)) hasLetter = true;
                if (Character.isDigit(c)) hasDigit = true;
            }
        }
        if (password == null || password.length() < 8 || !hasLetter || !hasDigit) {
            throw new InvalidInputException("Password must have at least 8 characters, a letter and a digit.");
        }
    }

    public static void checkRange(int value, String fieldName, int min, int max) throws InvalidInputException {
        if (value < min || value > max) {
            throw new InvalidInputException(fieldName + " must be between " + min + " and " + max + ".");
        }
    }
}
