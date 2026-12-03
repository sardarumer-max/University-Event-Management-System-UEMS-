package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.Event;
import service.EventService;
import service.OperationResult;
import service.RegistrationService;

/**
 * Attendance scanning, certificate issuing, and feedback submission screen (UC-11, UC-12, UC-13).
 */
public class AttendanceFeedbackPanel extends JPanel {

    private EventService eventService;
    private RegistrationService registrationService;
    private MainFrame mainFrame;

    private JComboBox<String> eventCombo;
    private JTextField qrField;
    private JTextField regIdField;
    private JTextField ratingField;
    private JTextField commentField;
    private JTextArea outputArea;
    private Event[] publishedEvents = new Event[0];

    public AttendanceFeedbackPanel(EventService eventService, RegistrationService registrationService,
                                   MainFrame mainFrame) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel formsPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Top section: Attendance & Certificates
        JPanel attSection = new JPanel(new BorderLayout(6, 6));
        JLabel attTitle = new JLabel("Organizer: Mark Attendance & Issue Certificates (UC-11 / UC-12)");
        attTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        attSection.add(attTitle, BorderLayout.NORTH);

        JPanel attFields = new JPanel(new GridLayout(2, 2, 8, 6));
        attFields.add(new JLabel("Select Event:"));
        eventCombo = new JComboBox<String>();
        attFields.add(eventCombo);

        attFields.add(new JLabel("Ticket QR Code (copy from My Registrations):"));
        qrField = new JTextField(16);
        attFields.add(qrField);
        attSection.add(attFields, BorderLayout.CENTER);

        JPanel attBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton markBtn = new JButton("Mark Attendance");
        JButton certBtn = new JButton("Issue Certificates");
        attBtns.add(markBtn);
        attBtns.add(certBtn);
        attSection.add(attBtns, BorderLayout.SOUTH);

        // Bottom section: Feedback
        JPanel fbSection = new JPanel(new BorderLayout(6, 6));
        JLabel fbTitle = new JLabel("Student: Submit Event Feedback (UC-13)");
        fbTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        fbSection.add(fbTitle, BorderLayout.NORTH);

        JPanel fbFields = new JPanel(new GridLayout(3, 2, 8, 6));
        fbFields.add(new JLabel("Registration ID (must be marked Present):"));
        regIdField = new JTextField(10);
        fbFields.add(regIdField);

        fbFields.add(new JLabel("Rating (1 to 5):"));
        ratingField = new JTextField(6);
        fbFields.add(ratingField);

        fbFields.add(new JLabel("Comment:"));
        commentField = new JTextField(24);
        fbFields.add(commentField);
        fbSection.add(fbFields, BorderLayout.CENTER);

        JPanel fbBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton fbBtn = new JButton("Submit Feedback");
        fbBtns.add(fbBtn);
        fbSection.add(fbBtns, BorderLayout.SOUTH);

        formsPanel.add(attSection);
        formsPanel.add(fbSection);
        add(formsPanel, BorderLayout.NORTH);

        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setText("Attendance records, e-certificates, and feedback updates appear here.");
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        markBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMarkAttendance();
            }
        });

        certBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleIssueCertificates();
            }
        });

        fbBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmitFeedback();
            }
        });
    }

    public void refreshEventChoices() {
        eventCombo.removeAllItems();
        publishedEvents = eventService.getPublishedEvents();
        for (int i = 0; i < publishedEvents.length; i++) {
            Event ev = publishedEvents[i];
            eventCombo.addItem("#" + ev.getEventId() + " - " + ev.getTitle());
        }
    }

    private void handleMarkAttendance() {
        int idx = eventCombo.getSelectedIndex();
        if (idx < 0 || idx >= publishedEvents.length) {
            JOptionPane.showMessageDialog(this, "No published event selected.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String qr = qrField.getText().trim();
        if (qr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a ticket QR code.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        OperationResult res = eventService.markAttendance(
                registrationService, publishedEvents[idx].getEventId(), qr);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Attendance Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mainFrame.refreshAll();
    }

    private void handleIssueCertificates() {
        int idx = eventCombo.getSelectedIndex();
        if (idx < 0 || idx >= publishedEvents.length) {
            JOptionPane.showMessageDialog(this, "No published event selected.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        OperationResult res = eventService.issueCertificates(
                registrationService, publishedEvents[idx].getEventId());
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Certificates Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleSubmitFeedback() {
        String regRaw = regIdField.getText().trim();
        String ratingRaw = ratingField.getText().trim();
        String comment = commentField.getText().trim();

        if (regRaw.isEmpty() || ratingRaw.isEmpty() || comment.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Registration ID, Rating (1-5), and Comment.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int regId;
        int rating;
        try {
            regId = Integer.parseInt(regRaw);
            rating = Integer.parseInt(ratingRaw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Registration ID and Rating must be whole numbers.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (rating < 1 || rating > 5) {
            JOptionPane.showMessageDialog(this,
                    "Rating must be between 1 and 5.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        OperationResult res = eventService.submitFeedback(registrationService, regId, rating, comment);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Feedback Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        commentField.setText("");
        mainFrame.refreshAll();
    }
}
