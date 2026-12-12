
package ui;

import config.DatabaseConnection;
import dao.TripDAO;
import model.Trip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TripManagementPanel extends JPanel {

    private final TripDAO tripDAO = new TripDAO();

    private JComboBox<ComboItem> busCombo;
    private JComboBox<ComboItem> routeCombo;

    private JTextField dateField;
    private JTextField timeField;

    private JTable tripTable;
    private DefaultTableModel tableModel;

    private int selectedTripId = -1;

    public TripManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createForm(), BorderLayout.SOUTH);

        loadBuses();
        loadRoutes();
        loadTrips();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Trip Management");
        title.setFont(new Font("Times New Roman", Font.BOLD, 24));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshData());

        panel.add(title, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane createTable() {

        String[] columns = {
                "Trip ID",
                "Bus Number",
                "Source",
                "Destination",
                "Journey Date",
                "Departure Time",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tripTable = new JTable(tableModel);
        tripTable.setRowHeight(28);
        tripTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tripTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tripTable.getSelectedRow();

                if (row >= 0) {
                    selectedTripId = Integer.parseInt(
                            tableModel.getValueAt(row, 0).toString()
                    );
                }
            }
        });

        return new JScrollPane(tripTable);
    }

    private JPanel createForm() {

        JPanel panel = new JPanel(new GridLayout(2, 5, 10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Trip Details"));

        busCombo = new JComboBox<>();
        routeCombo = new JComboBox<>();

        dateField = new JTextField();
        timeField = new JTextField();

        dateField.setToolTipText("Format: YYYY-MM-DD");
        timeField.setToolTipText("Format: HH:MM, 24-hour format");

        JButton addButton = new JButton("Add Trip");
        JButton statusButton = new JButton("Change Status");
        JButton deleteButton = new JButton("Delete Trip");
        JButton clearButton = new JButton("Clear");

        panel.add(new JLabel("Select Bus"));
        panel.add(new JLabel("Select Route"));
        panel.add(new JLabel("Journey Date"));
        panel.add(new JLabel("Departure Time"));
        panel.add(new JLabel("Actions"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        actions.setBackground(Color.WHITE);

        actions.add(addButton);
        actions.add(statusButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        panel.add(busCombo);
        panel.add(routeCombo);
        panel.add(dateField);
        panel.add(timeField);
        panel.add(actions);

        addButton.addActionListener(e -> addTrip());
        statusButton.addActionListener(e -> changeStatus());
        deleteButton.addActionListener(e -> deleteTrip());
        clearButton.addActionListener(e -> clearSelection());

        return panel;
    }

    private void loadBuses() {

        busCombo.removeAllItems();

        String sql = """
                SELECT bus_id, bus_number
                FROM buses
                WHERE status = 'ACTIVE'
                ORDER BY bus_number
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                busCombo.addItem(new ComboItem(
                        rs.getInt("bus_id"),
                        rs.getString("bus_number")
                ));
            }

        } catch (SQLException e) {
            showError("Unable to load buses: " + e.getMessage());
        }
    }

    private void loadRoutes() {

        routeCombo.removeAllItems();

        String sql = """
                SELECT route_id, source, destination
                FROM routes
                ORDER BY source
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String routeName = rs.getString("source")
                        + " → " + rs.getString("destination");

                routeCombo.addItem(new ComboItem(
                        rs.getInt("route_id"),
                        routeName
                ));
            }

        } catch (SQLException e) {
            showError("Unable to load routes: " + e.getMessage());
        }
    }

    private void loadTrips() {

        try {
            displayTrips(tripDAO.getAllTrips());
        } catch (Exception e) {
            showError("Unable to load trips: " + e.getMessage());
        }
    }

    private void displayTrips(List<Trip> trips) {

        tableModel.setRowCount(0);

        for (Trip trip : trips) {

            tableModel.addRow(new Object[]{
                    trip.getTripId(),
                    trip.getBusNumber(),
                    trip.getSource(),
                    trip.getDestination(),
                    trip.getJourneyDate(),
                    trip.getDepartureTime(),
                    trip.getStatus()
            });
        }
    }

    private void addTrip() {

        ComboItem bus = (ComboItem) busCombo.getSelectedItem();
        ComboItem route = (ComboItem) routeCombo.getSelectedItem();

        if (bus == null || route == null) {
            showError("Please add an active bus and at least one route first.");
            return;
        }

        try {

            String date = dateField.getText().trim();
            String time = timeField.getText().trim();

            LocalDate journeyDate = LocalDate.parse(date);
            LocalTime departureTime = LocalTime.parse(time);

            if (journeyDate.isBefore(LocalDate.now())) {
                showError("Journey date cannot be in the past.");
                return;
            }

            boolean success = tripDAO.addTrip(
                    bus.getId(),
                    route.getId(),
                    journeyDate.toString(),
                    departureTime.toString()
            );

            if (success) {
                JOptionPane.showMessageDialog(this, "Trip added successfully!");
                clearSelection();
                loadTrips();
            } else {
                showError("Could not add trip. Check the database.");
            }

        } catch (DateTimeParseException e) {
            showError("Invalid date or time. Use YYYY-MM-DD and HH:MM.");
        } catch (Exception e) {
            showError("Error adding trip: " + e.getMessage());
        }
    }

    private void changeStatus() {

        if (selectedTripId == -1) {
            showError("Please select a trip first.");
            return;
        }

        String[] statuses = {"SCHEDULED", "COMPLETED", "CANCELLED"};

        String selectedStatus = (String) JOptionPane.showInputDialog(
                this,
                "Select new trip status:",
                "Change Trip Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                statuses[0]
        );

        if (selectedStatus == null) {
            return;
        }

        try {

            if (tripDAO.updateTripStatus(selectedTripId, selectedStatus)) {
                JOptionPane.showMessageDialog(this, "Trip status updated!");
                clearSelection();
                loadTrips();
            } else {
                showError("Could not update trip status.");
            }

        } catch (Exception e) {
            showError("Error updating status: " + e.getMessage());
        }
    }

    private void deleteTrip() {

        if (selectedTripId == -1) {
            showError("Please select a trip first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this trip?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (tripDAO.deleteTrip(selectedTripId)) {
                JOptionPane.showMessageDialog(this, "Trip deleted successfully!");
                clearSelection();
                loadTrips();
            } else {
                showError("Could not delete trip.");
            }

        } catch (Exception e) {
            showError("Error deleting trip: " + e.getMessage());
        }
    }

    private void refreshData() {
        loadBuses();
        loadRoutes();
        loadTrips();
    }

    private void clearSelection() {

        selectedTripId = -1;

        tripTable.clearSelection();
        dateField.setText("");
        timeField.setText("");

        busCombo.setSelectedIndex(-1);
        routeCombo.setSelectedIndex(-1);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class ComboItem {

        private final int id;
        private final String name;

        public ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
