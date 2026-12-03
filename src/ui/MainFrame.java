package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import model.User;
import service.AuthService;
import service.DataStore;
import service.EventService;
import service.RegistrationService;
import service.ReportService;

/**
 * Main Swing window containing all UEMS screens inside a JTabbedPane.
 * Keeps business logic in service classes (SRP applied to UI).
 */
public class MainFrame extends JFrame {

    private DataStore dataStore;
    private AuthService authService;
    private EventService eventService;
    private RegistrationService registrationService;
    private ReportService reportService;

    private JLabel sessionLabel;
    private JTabbedPane tabbedPane;

    private LoginPanel loginPanel;
    private EventsPanel eventsPanel;
    private RegisterPanel registerPanel;
    private MyRegistrationsPanel myRegistrationsPanel;
    private OrganizerPanel organizerPanel;
    private AdminPanel adminPanel;
    private AttendanceFeedbackPanel attendanceFeedbackPanel;

    public MainFrame(DataStore dataStore, AuthService authService, EventService eventService,
                     RegistrationService registrationService, ReportService reportService) {
        this.dataStore = dataStore;
        this.authService = authService;
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.reportService = reportService;

        setTitle("University Event Management System (UEMS)");
        setSize(980, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        buildHeader();
        buildTabs();
        refreshAll();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 5));
        header.setBackground(new Color(30, 64, 115));

        JLabel title = new JLabel("  University Event Management System (UEMS)");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        sessionLabel = new JLabel("Not logged in  ");
        sessionLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sessionLabel.setForeground(new Color(220, 235, 255));

        header.add(title, BorderLayout.WEST);
        header.add(sessionLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void buildTabs() {
        tabbedPane = new JTabbedPane();

        loginPanel = new LoginPanel(authService, this);
        eventsPanel = new EventsPanel(eventService);
        registerPanel = new RegisterPanel(authService, eventService, registrationService, this);
        myRegistrationsPanel = new MyRegistrationsPanel(authService, registrationService);
        organizerPanel = new OrganizerPanel(dataStore, eventService, this);
        adminPanel = new AdminPanel(dataStore, eventService, reportService, this);
        attendanceFeedbackPanel = new AttendanceFeedbackPanel(eventService, registrationService, this);

        tabbedPane.addTab("1. Login", loginPanel);
        tabbedPane.addTab("2. Events", eventsPanel);
        tabbedPane.addTab("3. Register & Pay", registerPanel);
        tabbedPane.addTab("4. My Registrations", myRegistrationsPanel);
        tabbedPane.addTab("5. Organizer", organizerPanel);
        tabbedPane.addTab("6. Admin", adminPanel);
        tabbedPane.addTab("7. Attendance & Feedback", attendanceFeedbackPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void updateSessionStatus() {
        User u = authService.getCurrentUser();
        if (u == null) {
            sessionLabel.setText("Not logged in  ");
        } else {
            sessionLabel.setText("Logged in: " + u.getName() + " (" + u.getRole() + ")  ");
        }
    }

    public void refreshAll() {
        updateSessionStatus();
        eventsPanel.refreshEvents();
        registerPanel.refreshEventChoices();
        myRegistrationsPanel.refreshAllRegistrations();
        adminPanel.refreshPendingTable();
        attendanceFeedbackPanel.refreshEventChoices();
    }
}
