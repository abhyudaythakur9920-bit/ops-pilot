# OpsPilot - Intelligent IT Incident & Root Cause Management System

Console-based, menu-driven Core Java project. MySQL with JDBC. No frameworks.
All 42 Java files are in ONE folder and ONE package, so every file is easy to find
and easy to show your teacher: `src/opspilot/`.

## 1. Setup (one time)

1. Copy the MySQL Connector/J `.jar` file into the `lib` folder.
2. Open `config/db.properties` and write your MySQL root password instead of `YOUR_MYSQL_PASSWORD`.
3. Open a terminal inside the OpsPilot folder and run: `.\setup-database.bat`
   (it asks for your MySQL password and creates the database; running it again resets everything).

## 2. Run

VS Code: File > Open Folder > choose the OpsPilot folder. Open `src/opspilot/Main.java` and click Run.

Or in the terminal:
```
.\build.bat
.\run.bat
```

## 3. Logins

| Who | Email | Password |
|---|---|---|
| Administrator (created on first run) | admin@opspilot.com | Admin@123 |
| Employee | choose "Register" in the start menu | your own |
| Demo users (Admin menu > 12 Load demo data) | student1@opspilot.com, agent.network@opspilot.com | Demo@1234 |

## 4. Demo for the viva (5 minutes)

1. Login as admin > option 12 (Load demo data).
2. Wait 15 seconds > option 11: the background thread found a late ticket (SLA alert).
3. Option 7 (Root cause analysis): recurring Wi-Fi problem in Computer Lab 2 and the library printer.
4. Login as student1@opspilot.com > 1 Report a new incident (Network, "Wi-Fi down in lab", "Computer Lab 2").
   You will see the duplicate warning, then ticket number, priority score, team and deadline.
5. Login as agent.network@opspilot.com > view queue > accept > update status to IN_PROGRESS > RESOLVED (pick a root cause).
6. Admin > 8 Reports, 9 Save report, 10 Read saved reports.

## 5. Where everything is

Every class is a single `.java` file directly inside `src/opspilot/` - no sub-folders.
Open the folder in VS Code and you see the whole project in one list, alphabetically:

| File | Job |
|---|---|
| `Main.java` | Start of the program |
| `AppContext.java` | Creates every object once and hands them to the menus |
| `Role.java`, `Priority.java`, `Status.java`, `Category.java` | Fixed lists of values (enums) |
| `OpsPilotException.java`, `InvalidInputException.java`, `AuthException.java`, `IncidentNotFoundException.java` | Our own errors |
| `User.java` (abstract), `Employee.java`, `ITAgent.java`, `Admin.java` | The three kinds of user |
| `Incident.java`, `Team.java`, `IncidentUpdate.java` | Data classes |
| `UserDAO.java`, `IncidentDAO.java`, `TeamDAO.java` | All SQL / JDBC code |
| `AuthService.java`, `IncidentService.java`, `TeamService.java`, `ReportService.java`, `DemoData.java` | Business rules |
| `PriorityCalculator.java`, `DuplicateDetector.java`, `TeamRecommender.java`, `RootCauseAnalyzer.java` | Our own "intelligent" code |
| `SLAMonitor.java` | Background thread that checks deadlines, and holds the shared alert list |
| `Menu.java`, `MainMenu.java`, `EmployeeMenu.java`, `AgentMenu.java`, `AdminMenu.java`, `InputHelper.java`, `Display.java` | Console screens |
| `DBConnection.java`, `PasswordUtil.java`, `Validator.java`, `ReportWriter.java`, `TextUtil.java` | Helpers and file handling |

42 files, every one with a real job - none of them created just to reach a class count.

## 6. Syllabus: where each topic is used

| Topic | Where |
|---|---|
| Classes and objects, encapsulation | all data classes (private fields + getters/setters) |
| Inheritance | User -> Employee / ITAgent / Admin; OpsPilotException -> 3 exceptions |
| Polymorphism | getRole() and getWelcomeMessage() differ per user; MainMenu picks one of three Menu objects |
| Abstraction | abstract class User |
| Interfaces | Menu (implemented by 4 menu classes) |
| ArrayList, HashMap, TreeMap | RootCauseAnalyzer (HashMap counts, TreeMap sorts), ReportService, TeamService |
| Multithreading | SLAMonitor extends Thread (start, sleep, interrupt; state shown in Admin option 11) |
| Synchronization | SLAMonitor's alert methods: synchronized, shared by the background thread and the menus |
| JDBC and CRUD | UserDAO, IncidentDAO, TeamDAO: PreparedStatement everywhere, one transaction in IncidentDAO.deleteIncident |
| Lambdas and Streams | IncidentService.search / filterByStatus / getAtRisk, ReportService.topUrgent, sorting with lambdas |
| Exception handling | custom exceptions, try/catch in every menu, try-with-resources in DAOs |
| File handling | ReportWriter writes reports, reads them back, appends logs/sla.log |

## 7. How the smart parts work

* **Priority:** score = category points + people affected + location (server room, lab...) + urgent words ("down", "outage"...).
  70+ CRITICAL, 50+ HIGH, 30+ MEDIUM, else LOW. Critical tickets get half the SLA time, high get three quarters.
* **Duplicates:** 60% shared words + 20% same category + 20% same location, against active tickets of the last 48 hours. 50% or more = possible duplicate.
* **Team recommendation:** the category gives 2 points to its team, each keyword found in the text gives 1 point to its team. Highest score wins.
* **Root cause analysis:** groups recent incidents by category + location (HashMap), ranks the groups (TreeMap), counts repeated keywords, and suggests an area to investigate.
  Agents also pick the confirmed root cause when they resolve a ticket.
* **SLA monitor:** a daemon thread wakes every 15 seconds, finds late active tickets in MySQL, marks them breached, adds an alert and writes logs/sla.log.

## 8. Tests

`.\build.bat` then `.\run-tests.bat` runs 20 checks of the logic classes (no database needed).

## 9. Notes

* Passwords are saved as SHA-256 hashes, never as plain text.
* All SQL uses PreparedStatement.
* Do not share `config/db.properties` after you write your real password in it.
