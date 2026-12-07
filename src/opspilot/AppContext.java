package opspilot;


/** Creates all objects once and gives them to the menus. */
public class AppContext {

    private UserDAO userDAO = new UserDAO();
    private TeamDAO teamDAO = new TeamDAO();
    private IncidentDAO incidentDAO = new IncidentDAO();
    private ReportWriter reportWriter = new ReportWriter();

    private AuthService authService = new AuthService(userDAO);
    private TeamService teamService = new TeamService(teamDAO, incidentDAO);
    private IncidentService incidentService = new IncidentService(incidentDAO, teamDAO, userDAO);
    private ReportService reportService = new ReportService(incidentDAO, reportWriter);
    private DemoData demoData = new DemoData(authService, incidentService, teamDAO, userDAO);

    private SLAMonitor slaMonitor = new SLAMonitor(incidentDAO, reportWriter, 15);

    public AuthService getAuthService() { return authService; }
    public TeamService getTeamService() { return teamService; }
    public IncidentService getIncidentService() { return incidentService; }
    public ReportService getReportService() { return reportService; }
    public DemoData getDemoData() { return demoData; }
    public SLAMonitor getSlaMonitor() { return slaMonitor; }
}
