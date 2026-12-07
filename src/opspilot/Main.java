package opspilot;

import java.sql.Connection;
import java.sql.SQLException;

/** Start the program from here. Run it from the OpsPilot project folder. */
public class Main {

    public static void main(String[] args) {
        System.out.println("Starting OpsPilot...");

        // 1. Check the database connection
        try {
            Connection con = DBConnection.getConnection();
            con.close();
            System.out.println("Connected to the OpsPilot database.");
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL: " + e.getMessage());
            System.out.println("Check that:");
            System.out.println("  1. MySQL is running.");
            System.out.println("  2. config/db.properties has your correct MySQL password.");
            System.out.println("  3. You ran setup-database.bat.");
            System.out.println("  4. The MySQL connector .jar file is inside the lib folder.");
            return;
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }

        AppContext ctx = new AppContext();
        try {
            // 2. First run: create the admin account
            if (ctx.getAuthService().createDefaultAdminIfMissing()) {
                System.out.println("First run: administrator account created.");
                System.out.println("  Email: " + AuthService.ADMIN_EMAIL);
                System.out.println("  Password: " + AuthService.ADMIN_PASSWORD);
            }

            // 3. Start the background SLA thread (daemon = it stops when the program ends)
            ctx.getSlaMonitor().setDaemon(true);
            ctx.getSlaMonitor().start();

            // 4. Show the menu
            new MainMenu(ctx, new InputHelper()).show();

        } catch (OpsPilotException | SQLException e) {
            System.out.println("Fatal error: " + e.getMessage());
        } finally {
            ctx.getSlaMonitor().stopMonitor();
            System.out.println("Goodbye!");
        }
    }
}
