package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Event;
import service.AllCriteria;
import service.DepartmentCriteria;
import service.EventService;
import service.KeywordCriteria;
import service.MaxFeeCriteria;
import service.SearchCriteria;

/**
 * Browse & search published events screen (UC-02).
 * Demonstrates OCP: delegates filtering to SearchCriteria implementations.
 */
public class EventsPanel extends JPanel {

    private static final String[] SEARCH_MODES = {
            "All Published",
            "Keyword",
            "Maximum Fee (Rs)",
            "Department"
    };

    private EventService eventService;
    private JComboBox<String> modeCombo;
    private JTextField queryField;
    private DefaultTableModel tableModel;
    private JTable eventsTable;
    private JLabel countLabel;

    public EventsPanel(EventService eventService) {
        this.eventService = eventService;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Browse & Search Published Events (UC-02)");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.add(new JLabel("Filter By:"));
        modeCombo = new JComboBox<String>(SEARCH_MODES);
        searchBar.add(modeCombo);

        searchBar.add(new JLabel("Value:"));
        queryField = new JTextField(18);
        searchBar.add(queryField);

        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        top.add(searchBar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "Department", "Date & Time", "Venue", "Fee (Rs)", "Seats", "Status", "Avg Rating"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        eventsTable = new JTable(tableModel);
        eventsTable.setRowHeight(24);
        add(new JScrollPane(eventsTable), BorderLayout.CENTER);

        countLabel = new JLabel("Showing 0 published event(s).");
        add(countLabel, BorderLayout.SOUTH);

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearch();
            }
        });

        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modeCombo.setSelectedIndex(0);
                queryField.setText("");
                loadEvents(eventService.searchEvents(new AllCriteria()));
            }
        });
    }

    private void handleSearch() {
        String mode = (String) modeCombo.getSelectedItem();
        String raw = queryField.getText().trim();
        SearchCriteria criteria;

        if ("All Published".equals(mode)) {
            criteria = new AllCriteria();
        } else if ("Keyword".equals(mode)) {
            if (raw.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a keyword to search event titles.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria = new KeywordCriteria(raw);
        } else if ("Maximum Fee (Rs)".equals(mode)) {
            if (raw.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a maximum fee amount (e.g. 300).",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double maxFee = Double.parseDouble(raw);
                if (maxFee < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Maximum fee cannot be negative.",
                            "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                criteria = new MaxFeeCriteria(maxFee);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Maximum fee must be a valid number.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (raw.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a department name (e.g. CS, SE, Career, Sports).",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria = new DepartmentCriteria(raw);
        }

        loadEvents(eventService.searchEvents(criteria));
    }

    public void refreshEvents() {
        loadEvents(eventService.searchEvents(new AllCriteria()));
    }

    private void loadEvents(Event[] list) {
        tableModel.setRowCount(0);
        for (int i = 0; i < list.length; i++) {
            Event ev = list[i];
            tableModel.addRow(new Object[]{
                    ev.getEventId(),
                    ev.getTitle(),
                    ev.getDepartment(),
                    ev.getStartTime(),
                    ev.getVenue().getName(),
                    ev.isPaid() ? String.format("%.2f", ev.getFee()) : "Free",
                    ev.getSeatsTaken() + " / " + ev.getCapacity(),
                    ev.getStatus(),
                    String.format("%.1f", ev.getAverageRating())
            });
        }
        countLabel.setText("Showing " + list.length + " published event(s).");
    }
}
