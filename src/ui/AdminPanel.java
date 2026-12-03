package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Event;
import service.DataStore;
import service.EventService;
import service.OperationResult;
import service.ReportService;

/**
 * Administrator proposal approval and reporting screen (UC-09, UC-14).
 */
public class AdminPanel extends JPanel {

    private DataStore dataStore;
    private EventService eventService;
    private ReportService reportService;
    private MainFrame mainFrame;

    private DefaultTableModel pendingModel;
    private JTextField eventIdField;
    private JTextField remarksField;
    private JTextArea outputArea;

    public AdminPanel(DataStore dataStore, EventService eventService,
                      ReportService reportService, MainFrame mainFrame) {
        this.dataStore = dataStore;
        this.eventService = eventService;
        this.reportService = reportService;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Administrator: Pending Proposals & Reports (UC-09 / UC-14)");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "Department", "Date & Time", "Venue", "Capacity", "Fee (Rs)", "Organizer"};
        pendingModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable pendingTable = new JTable(pendingModel);
        pendingTable.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(pendingTable);
        top.add(tableScroll, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.add(new JLabel("Event ID:"));
        eventIdField = new JTextField(6);
        controls.add(eventIdField);

        controls.add(new JLabel("Remarks:"));
        remarksField = new JTextField("Approved by Student Affairs", 18);
        controls.add(remarksField);

        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        JButton reportBtn = new JButton("Generate Report");
        controls.add(approveBtn);
        controls.add(rejectBtn);
        controls.add(reportBtn);
        top.add(controls, BorderLayout.SOUTH);

        outputArea = new JTextArea(11, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setText("Pending proposals are listed above. Enter an Event ID to Approve/Reject, or click Generate Report.");

        JPanel centerSplit = new JPanel(new GridLayout(2, 1, 8, 8));
        centerSplit.add(top);
        centerSplit.add(new JScrollPane(outputArea));
        add(centerSplit, BorderLayout.CENTER);

        approveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDecision(true);
            }
        });

        rejectBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDecision(false);
            }
        });

        reportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String report = reportService.generateReport(dataStore.getEvents(), dataStore.getEventCount());
                outputArea.setText(report);
            }
        });
    }

    public void refreshPendingTable() {
        pendingModel.setRowCount(0);
        Event[] pending = eventService.getPendingEvents();
        for (int i = 0; i < pending.length; i++) {
            Event ev = pending[i];
            pendingModel.addRow(new Object[]{
                    ev.getEventId(),
                    ev.getTitle(),
                    ev.getDepartment(),
                    ev.getStartTime(),
                    ev.getVenue().getName(),
                    ev.getCapacity(),
                    ev.getFee(),
                    ev.getOrganizerName()
            });
        }
    }

    private void handleDecision(boolean approve) {
        String idRaw = eventIdField.getText().trim();
        String remarks = remarksField.getText().trim();
        if (idRaw.isEmpty() || remarks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both Event ID and Remarks.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        int eventId;
        try {
            eventId = Integer.parseInt(idRaw);
            if (eventId <= 0) {
                JOptionPane.showMessageDialog(this, "Event ID must be a positive integer.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Event ID must be numeric.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        OperationResult res = approve
                ? eventService.approveEvent(eventId, remarks)
                : eventService.rejectEvent(eventId, remarks);

        outputArea.setText(res.getMessage());
        if (!res.isSuccess()) {
            JOptionPane.showMessageDialog(this, res.getMessage(), "Decision Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        eventIdField.setText("");
        mainFrame.refreshAll();
    }
}
