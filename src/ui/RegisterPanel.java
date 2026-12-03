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
import model.Student;
import service.AuthService;
import service.EventService;
import service.OperationResult;
import service.RegistrationService;

/**
 * Registration, Payment, Waitlist, and Cancellation screen (UC-03, UC-04, UC-05, UC-06).
 */
public class RegisterPanel extends JPanel {

    private AuthService authService;
    private EventService eventService;
    private RegistrationService registrationService;
    private MainFrame mainFrame;

    private JTextField rollNoField;
    private JComboBox<String> eventCombo;
    private JTextField walletField;
    private JTextField regIdField;
    private JTextArea outputArea;
    private Event[] displayedEvents = new Event[0];

    public RegisterPanel(AuthService authService, EventService eventService,
                         RegistrationService registrationService, MainFrame mainFrame) {
        this.authService = authService;
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Event Registration, Payment & Cancellation (UC-03 to UC-06)");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 8));
        form.add(new JLabel("Student Roll No (e.g. 24P-0101, 24P-0102, 24P-0103):"));
        rollNoField = new JTextField(16);
        form.add(rollNoField);

        form.add(new JLabel("Published Event:"));
        eventCombo = new JComboBox<String>();
        form.add(eventCombo);

        form.add(new JLabel("Wallet Balance in Rs (used for paid events / retry):"));
        walletField = new JTextField("500", 16);
        form.add(walletField);

        form.add(new JLabel("Registration ID (only for Retry Payment / Cancel):"));
        regIdField = new JTextField(16);
        form.add(regIdField);

        top.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton registerBtn = new JButton("Register for Event");
        JButton retryBtn = new JButton("Retry Payment");
        JButton cancelBtn = new JButton("Cancel Registration");
        buttons.add(registerBtn);
        buttons.add(retryBtn);
        buttons.add(cancelBtn);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        outputArea = new JTextArea(12, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setText("Registration results, receipts, QR e-tickets, and notifications appear here.");
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        retryBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRetry();
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCancel();
            }
        });
    }

    public void refreshEventChoices() {
        eventCombo.removeAllItems();
        displayedEvents = eventService.getPublishedEvents();
        for (int i = 0; i < displayedEvents.length; i++) {
            Event ev = displayedEvents[i];
            String price = ev.isPaid() ? ("Rs " + ev.getFee()) : "Free";
            eventCombo.addItem("#" + ev.getEventId() + " - " + ev.getTitle()
                    + " (" + price + ", " + ev.getSeatsTaken() + "/" + ev.getCapacity() + ", " + ev.getStatus() + ")");
        }
    }

    private void handleRegister() {
        String roll = rollNoField.getText().trim();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a student roll number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Student student = authService.findStudentByRollNo(roll);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "Student '" + roll + "' not found.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int idx = eventCombo.getSelectedIndex();
        if (idx < 0 || idx >= displayedEvents.length) {
            JOptionPane.showMessageDialog(this, "No published event selected.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Event event = displayedEvents[idx];

        double wallet = 0.0;
        if (event.isPaid() && event.hasSeats()) {
            String walletRaw = walletField.getText().trim();
            if (walletRaw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your wallet balance for this paid event.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                wallet = Double.parseDouble(walletRaw);
                if (wallet < 0) {
                    JOptionPane.showMessageDialog(this, "Wallet balance cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Wallet balance must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        OperationResult res = registrationService.register(student, event, wallet);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Registration Notice", JOptionPane.WARNING_MESSAGE);
        }
        mainFrame.refreshAll();
    }

    private void handleRetry() {
        String regRaw = regIdField.getText().trim();
        String walletRaw = walletField.getText().trim();
        if (regRaw.isEmpty() || walletRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both Registration ID and Wallet Balance to retry payment.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int regId;
        double wallet;
        try {
            regId = Integer.parseInt(regRaw);
            wallet = Double.parseDouble(walletRaw);
            if (regId <= 0 || wallet < 0) {
                JOptionPane.showMessageDialog(this, "Registration ID must be positive and wallet balance non-negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Registration ID and Wallet Balance must be numeric.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        OperationResult res = registrationService.retryPayment(regId, wallet);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Payment Notice", JOptionPane.WARNING_MESSAGE);
        }
        mainFrame.refreshAll();
    }

    private void handleCancel() {
        String regRaw = regIdField.getText().trim();
        if (regRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the Registration ID to cancel.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int regId;
        try {
            regId = Integer.parseInt(regRaw);
            if (regId <= 0) {
                JOptionPane.showMessageDialog(this, "Registration ID must be a positive integer.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Registration ID must be a valid integer.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel Registration #" + regId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        OperationResult res = registrationService.cancel(regId);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Cancellation Error", JOptionPane.ERROR_MESSAGE);
        }
        mainFrame.refreshAll();
    }
}
