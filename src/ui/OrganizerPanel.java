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

import model.Venue;
import service.DataStore;
import service.EventService;
import service.OperationResult;

/**
 * Organizer proposal submission screen (UC-07, UC-08).
 */
public class OrganizerPanel extends JPanel {

    private DataStore dataStore;
    private EventService eventService;
    private MainFrame mainFrame;

    private JTextField titleField;
    private JTextField departmentField;
    private JTextField startTimeField;
    private JTextField hoursField;
    private JTextField capacityField;
    private JTextField feeField;
    private JComboBox<String> venueCombo;
    private JTextArea outputArea;
    private Venue[] venues;

    public OrganizerPanel(DataStore dataStore, EventService eventService, MainFrame mainFrame) {
        this.dataStore = dataStore;
        this.eventService = eventService;
        this.mainFrame = mainFrame;
        this.venues = dataStore.getVenues();
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Organizer: Create Event Proposal (UC-07 / UC-08)");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 6));
        form.add(new JLabel("Event Title:"));
        titleField = new JTextField(20);
        form.add(titleField);

        form.add(new JLabel("Department / Category (e.g. CS, SE, Sports):"));
        departmentField = new JTextField("CS", 20);
        form.add(departmentField);

        form.add(new JLabel("Date & Time (yyyy-mm-dd hh:mm):"));
        startTimeField = new JTextField("2026-12-20 11:00", 20);
        form.add(startTimeField);

        form.add(new JLabel("Hours From Now Until Event:"));
        hoursField = new JTextField("200", 20);
        form.add(hoursField);

        form.add(new JLabel("Capacity:"));
        capacityField = new JTextField("40", 20);
        form.add(capacityField);

        form.add(new JLabel("Fee in Rs (0 for Free):"));
        feeField = new JTextField("0", 20);
        form.add(feeField);

        form.add(new JLabel("Venue:"));
        venueCombo = new JComboBox<String>();
        for (int i = 0; i < venues.length; i++) {
            venueCombo.addItem(venues[i].getName() + " (max " + venues[i].getCapacity() + ")");
        }
        form.add(venueCombo);

        top.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton submitBtn = new JButton("Submit Proposal");
        btnPanel.add(submitBtn);
        top.add(btnPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        outputArea = new JTextArea(8, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setText("Organizer: " + dataStore.getOrganizer().getName()
                + " (" + dataStore.getOrganizer().getSocietyName() + ")\n"
                + "Fill the proposal fields above and click Submit Proposal.");
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        submitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmit();
            }
        });
    }

    private void handleSubmit() {
        String title = titleField.getText().trim();
        String dept = departmentField.getText().trim();
        String startTime = startTimeField.getText().trim();
        String hoursRaw = hoursField.getText().trim();
        String capRaw = capacityField.getText().trim();
        String feeRaw = feeField.getText().trim();

        if (title.isEmpty() || dept.isEmpty() || startTime.isEmpty()
                || hoursRaw.isEmpty() || capRaw.isEmpty() || feeRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All proposal fields are required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int hours;
        int capacity;
        double fee;
        try {
            hours = Integer.parseInt(hoursRaw);
            capacity = Integer.parseInt(capRaw);
            fee = Double.parseDouble(feeRaw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Hours, Capacity, and Fee must be valid numbers.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int venueIdx = venueCombo.getSelectedIndex();
        if (venueIdx < 0 || venueIdx >= venues.length) {
            JOptionPane.showMessageDialog(this, "Please select a venue.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        OperationResult res = eventService.submitProposal(
                title, startTime, hours, capacity, fee, venues[venueIdx], dept);
        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Proposal Rejected", JOptionPane.ERROR_MESSAGE);
            return;
        }

        titleField.setText("");
        mainFrame.refreshAll();
    }
}
