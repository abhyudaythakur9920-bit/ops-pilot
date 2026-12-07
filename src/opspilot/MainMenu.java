package opspilot;

import java.sql.SQLException;

/** The first screen: login, register or exit. */
public class MainMenu implements Menu {

    private AppContext ctx;
    private InputHelper input;

    public MainMenu(AppContext ctx, InputHelper input) {
        this.ctx = ctx;
        this.input = input;
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("  OpsPilot - IT Incident & Root Cause Manager");
            System.out.println("==============================================");
            System.out.println("1. Login");
            System.out.println("2. Register as employee");
            System.out.println("0. Exit");
            int choice = input.readNumber("Choose an option", 0, 2);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    login();
                } else {
                    register();
                }
            } catch (OpsPilotException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void login() throws OpsPilotException, SQLException {
        String email = input.readRequiredText("Email");
        String password = input.readRequiredText("Password");
        User user = ctx.getAuthService().login(email, password);

        // Polymorphism: all three menus are of type Menu, but each one behaves differently.
        Menu menu;
        switch (user.getRole()) {
            case EMPLOYEE:
                menu = new EmployeeMenu(ctx, input, user);
                break;
            case IT_AGENT:
                menu = new AgentMenu(ctx, input, user);
                break;
            default:
                menu = new AdminMenu(ctx, input, user);
                break;
        }
        System.out.println();
        System.out.println(user.getWelcomeMessage());   // polymorphism again
        menu.show();
    }

    private void register() throws OpsPilotException, SQLException {
        String name = input.readRequiredText("Full name");
        String email = input.readRequiredText("Email");
        String department = input.readRequiredText("Department");
        String password = input.readRequiredText("Password (8+ characters, a letter and a digit)");
        ctx.getAuthService().register(name, email, password, department);
        System.out.println("Registration successful. You can login now.");
    }
}
