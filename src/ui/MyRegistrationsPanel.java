package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Registration;
import model.Student;
import service.AuthService;
import service.RegistrationService;

/**
 * View student registrations and QR e-tickets screen.
 */
public class MyRegistrationsPanel extends JPanel {

    private AuthService authService;
    private RegistrationService registrationService;

    private JTextField rollNoField;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    public MyRegistrationsPanel(AuthService authService, RegistrationService registrationService) {
        this.authService = authService;
        this.registrationService = registrationService;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("My Registrations & QR E-Tickets");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.add(new JLabel("Student Roll No:"));
        rollNoField = new JTextField(14);
        bar.add(rollNoField);

        JButton filterBtn = new JButton("Filter by Roll No");
        JButton showAllBtn = new JButton("Show All");
        bar.add(filterBtn);
        bar.add(showAllBtn);
        top.add(bar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        String[] columns = {"Reg ID", "Student", "Roll No", "Event", "Status", "Waitlist Pos", "QR Code", "Present"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        countLabel = new JLabel("Showing 0 registration(s).");
        add(countLabel, BorderLayout.SOUTH);

        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFilter();
            }
        });

        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rollNoField.setText("");
                refreshAllRegistrations();
            }
        });
    }

    private void handleFilter() {
        String roll = rollNoField.getText().trim();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a student roll number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Student s = authService.findStudentByRollNo(roll);
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Student '" + roll + "' not found.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Registration[] regs = registrationService.getRegistrationsForStudent(s);
        populateTable(regs, regs.length);
    }

    public void refreshAllRegistrations() {
        String roll = rollNoField.getText().trim();
        if (!roll.isEmpty()) {
            Student s = authService.findStudentByRollNo(roll);
            if (s != null) {
                Registration[] filtered = registrationService.getRegistrationsForStudent(s);
                populateTable(filtered, filtered.length);
                return;
            }
        }
        populateTable(registrationService.getRegistrations(), registrationService.getRegCount());
    }

    private void populateTable(Registration[] list, int count) {
        tableModel.setRowCount(0);
        for (int i = 0; i < count; i++) {
            Registration r = list[i];
            String wait = r.getStatus().equals("WAITLISTED") ? String.valueOf(r.getWaitlistPosition()) : "-";
            String qr = (r.getTicket() != null) ? r.getTicket().getQrCode() : "-";
            String present = (r.getAttendance() != null && r.getAttendance().isPresent()) ? "Yes" : "No";
            tableModel.addRow(new Object[]{
                    r.getRegId(),
                    r.getStudent().getName(),
                    r.getStudent().getRollNo(),
                    r.getEvent().getTitle(),
                    r.getStatus(),
                    wait,
                    qr,
                    present
            });
        }
        countLabel.setText("Showing " + count + " registration(s).");
    }
}
