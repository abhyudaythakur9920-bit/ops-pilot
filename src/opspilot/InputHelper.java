package opspilot;

import java.util.Scanner;

/** All keyboard input goes through this class. */
public class InputHelper {

    private Scanner scanner = new Scanner(System.in);

    public String readText(String question) {
        System.out.print(question + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    /** Asks again and again until the user types something. */
    public String readRequiredText(String question) {
        String text = readText(question);
        while (text.isEmpty()) {
            System.out.println("  This cannot be empty.");
            text = readText(question);
        }
        return text;
    }

    /** Asks again and again until the user types a number between min and max. */
    public int readNumber(String question, int min, int max) {
        while (true) {
            String text = readText(question);
            try {
                int number = Integer.parseInt(text);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  That is not a number.");
            }
        }
    }

    public boolean askYesNo(String question) {
        String answer = readText(question + " (y/n)").toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }

    public void pause() {
        readText("Press Enter to continue");
    }
}
