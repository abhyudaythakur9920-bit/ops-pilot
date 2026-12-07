import opspilot.*;
import java.time.LocalDateTime;
import java.util.*;

/** Tests the logic classes without a database. Run with run-tests.bat. */
public class SelfTest {
    static int nextId = 1;
    static int passed = 0;

    static Incident make(String title, String desc, Category cat, String place, int people, int daysAgo, Status st) {
        Incident i = new Incident();
        i.setIncidentId(nextId++);
        i.setTicketNo("INC-T-" + i.getIncidentId());
        i.setTitle(title); i.setDescription(desc); i.setCategory(cat); i.setLocation(place);
        i.setPeopleAffected(people); i.setStatus(st);
        i.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return i;
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) System.exit(1);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Priority
        PriorityCalculator pc = new PriorityCalculator();
        Incident wifi = make("Wi-Fi down in lab", "Students cannot connect to the wifi router", Category.NETWORK, "Computer Lab 2", 40, 0, Status.OPEN);
        Incident printer = make("Printer jam", "paper jam", Category.HARDWARE, "Staff room", 1, 0, Status.OPEN);
        Incident server = make("Server down", "Outage affects everyone", Category.NETWORK, "Server Room", 300, 0, Status.OPEN);
        int sw = pc.calculateScore(wifi), sp = pc.calculateScore(printer), ss = pc.calculateScore(server);
        System.out.println("scores: wifi=" + sw + " printer=" + sp + " server=" + ss);
        check("server outage is CRITICAL", pc.getPriority(ss) == Priority.CRITICAL);
        check("printer jam is LOW", pc.getPriority(sp) == Priority.LOW);
        check("score order server > wifi > printer", ss > sw && sw > sp);

        // Duplicates
        DuplicateDetector dd = new DuplicateDetector();
        Incident old1 = make("WiFi not working in lab", "No wifi in the lab", Category.NETWORK, "Computer Lab 2", 10, 0, Status.OPEN);
        Incident old2 = make("Printer jammed", "paper jam error", Category.HARDWARE, "Library", 1, 0, Status.OPEN);
        Incident old3 = make("Wi-Fi down in lab", "wifi", Category.NETWORK, "Computer Lab 2", 5, 0, Status.CLOSED);
        Incident draft = make("Wi-Fi down in lab", "Cannot connect to wifi", Category.NETWORK, "computer lab 2", 5, 0, Status.OPEN);
        List<Incident> found = dd.findDuplicates(draft, Arrays.asList(old1, old2, old3));
        check("finds the wifi duplicate only (closed one ignored)", found.size() == 1 && found.get(0) == old1);
        Incident other = make("Projector broken", "projector shows no image", Category.HARDWARE, "Hall A", 1, 0, Status.OPEN);
        check("no false duplicate", dd.findDuplicates(other, Arrays.asList(old1, old2)).isEmpty());

        // Team recommender
        TeamRecommender tr = new TeamRecommender();
        check("wifi -> Network Support", tr.recommendTeamName(wifi).equals("Network Support"));
        Incident pw = make("Forgot password", "cannot login to my account", Category.ACCOUNT, "Hostel", 1, 0, Status.OPEN);
        check("password -> Security Team", tr.recommendTeamName(pw).equals("Security Team"));
        Incident mouse = make("Mouse broken", "the mouse of my computer is broken", Category.OTHER, "Office", 1, 0, Status.OPEN);
        check("keywords beat the category (mouse -> Hardware)", tr.recommendTeamName(mouse).equals("Hardware Support"));

        // Root cause analysis
        List<Incident> history = new ArrayList<>();
        String[] titles = {"Wi-Fi not working in lab", "WiFi down in computer lab", "Internet slow in lab", "Wi-Fi disconnecting in lab", "No internet in computer lab"};
        for (int k = 0; k < 5; k++) {
            history.add(make(titles[k], "Students cannot connect to the wifi router in the lab", Category.NETWORK, "Computer Lab 2", 20, 10 - 2 * k, Status.OPEN));
        }
        for (int k = 0; k < 3; k++) {
            history.add(make("Printer jammed in library", "paper jam error", Category.HARDWARE, "Library", 3, 6 - k, Status.OPEN));
        }
        history.add(make("Old problem", "old", Category.SOFTWARE, "Office", 1, 90, Status.CLOSED));
        List<String> report = new RootCauseAnalyzer().analyze(history, 30, 3);
        report.forEach(l -> System.out.println("   " + l));
        check("top pattern is Network at computer lab 2 with 5", report.get(0).contains("Network problems at computer lab 2") && report.get(0).contains("5 incidents"));
        check("library printer pattern found", report.stream().anyMatch(l -> l.contains("Hardware problems at library") && l.contains("3 incidents")));
        check("old incident ignored", report.stream().noneMatch(l -> l.contains("office")));

        // Status rules
        check("OPEN -> RESOLVED not allowed", !Status.OPEN.canMoveTo(Status.RESOLVED));
        check("RESOLVED -> CLOSED allowed", Status.RESOLVED.canMoveTo(Status.CLOSED));
        check("CLOSED is final", !Status.CLOSED.canMoveTo(Status.OPEN));

        // Passwords and validation
        String h = PasswordUtil.hash("Admin@123");
        check("hash has 64 characters and hides the password", h.length() == 64 && !h.contains("Admin"));
        check("password check works", PasswordUtil.matches("Admin@123", h) && !PasswordUtil.matches("admin@123", h));
        try { Validator.checkPassword("short1"); check("weak password rejected", false); } catch (Exception e) { check("weak password rejected", true); }
        try { Validator.checkEmail("not-an-email"); check("bad email rejected", false); } catch (Exception e) { check("bad email rejected", true); }
        check("email is cleaned", Validator.checkEmail(" Asha@College.EDU ").equals("asha@college.edu"));

        // Synchronized alert board used by 4 threads at once
        SLAMonitor board = new SLAMonitor(null, new ReportWriter(), 9999);
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> { for (int k = 0; k < 500; k++) board.addAlert("x"); });
            threads[t].start();
        }
        for (Thread t : threads) t.join();
        check("AlertBoard kept all 2000 alerts from 4 threads", board.getAlerts().size() == 2000);
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }
}
