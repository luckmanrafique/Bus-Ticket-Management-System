
package ui;

import dao.RouteDAO;
import model.Route;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RouteManagementPanel extends JPanel {

    private final RouteDAO routeDAO = new RouteDAO();

    private JTable routeTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JTextField sourceField;
    private JTextField destinationField;
    private JTextField distanceField;
    private JTextField fareField;

    private int selectedRouteId = -1;

    public RouteManagementPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createFormPanel(), BorderLayout.SOUTH);

        loadRoutes();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Route Management");
        title.setFont(new Font("Times New Roman", Font.BOLD, 24));

        searchField = new JTextField(18);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> searchRoutes());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadRoutes();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        panel.add(title, BorderLayout.WEST);
        panel.add(searchPanel, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane createCenterPanel() {
        String[] columns = {
                "Route ID", "Source", "Destination", "Distance", "Fare"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        routeTable = new JTable(tableModel);
        routeTable.setRowHeight(28);
        routeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        routeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        return new JScrollPane(routeTable);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 5, 10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Route Details"));

        sourceField = new JTextField();
        destinationField = new JTextField();
        distanceField = new JTextField();
        fareField = new JTextField();

        JButton addButton = new JButton("Add Route");
        JButton updateButton = new JButton("Update Route");
        JButton deleteButton = new JButton("Delete Route");
        JButton clearButton = new JButton("Clear");

        panel.add(new JLabel("Source"));
        panel.add(new JLabel("Destination"));
        panel.add(new JLabel("Distance (km)"));
        panel.add(new JLabel("Fare"));
        panel.add(new JLabel("Actions"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        actions.setBackground(Color.WHITE);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        panel.add(sourceField);
        panel.add(destinationField);
        panel.add(distanceField);
        panel.add(fareField);
        panel.add(actions);

        addButton.addActionListener(e -> addRoute());
        updateButton.addActionListener(e -> updateRoute());
        deleteButton.addActionListener(e -> deleteRoute());
        clearButton.addActionListener(e -> clearForm());

        return panel;
    }

    private void loadRoutes() {
        try {
            displayRoutes(routeDAO.getAllRoutes());
        } catch (Exception e) {
            showError("Unable to load routes: " + e.getMessage());
        }
    }

    private void searchRoutes() {
        try {
            String keyword = searchField.getText().trim();
            displayRoutes(routeDAO.searchRoutes(keyword));
        } catch (Exception e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void displayRoutes(List<Route> routes) {
        tableModel.setRowCount(0);

        for (Route route : routes) {
            tableModel.addRow(new Object[]{
                    route.getRouteId(),
                    route.getSource(),
                    route.getDestination(),
                    route.getDistance(),
                    route.getFare()
            });
        }
    }

    private void fillFormFromSelection() {
        int row = routeTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedRouteId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        sourceField.setText(tableModel.getValueAt(row, 1).toString());
        destinationField.setText(tableModel.getValueAt(row, 2).toString());
        distanceField.setText(tableModel.getValueAt(row, 3).toString());
        fareField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void addRoute() {
        try {
            Route route = readForm(0);

            if (route == null) {
                return;
            }

            if (routeDAO.addRoute(route)) {
                JOptionPane.showMessageDialog(this, "Route added successfully!");
                clearForm();
                loadRoutes();
            } else {
                showError("Could not add route.");
            }

        } catch (NumberFormatException e) {
            showError("Distance and fare must be valid numbers.");
        } catch (Exception e) {
            showError("Error adding route: " + e.getMessage());
        }
    }

    private void updateRoute() {
        if (selectedRouteId == -1) {
            showError("Please select a route first.");
            return;
        }

        try {
            Route route = readForm(selectedRouteId);

            if (route == null) {
                return;
            }

            if (routeDAO.updateRoute(route)) {
                JOptionPane.showMessageDialog(this, "Route updated successfully!");
                clearForm();
                loadRoutes();
            } else {
                showError("Route could not be updated.");
            }

        } catch (NumberFormatException e) {
            showError("Distance and fare must be valid numbers.");
        } catch (Exception e) {
            showError("Error updating route: " + e.getMessage());
        }
    }

    private void deleteRoute() {
        if (selectedRouteId == -1) {
            showError("Please select a route first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this route?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (routeDAO.deleteRoute(selectedRouteId)) {
                JOptionPane.showMessageDialog(this, "Route deleted successfully!");
                clearForm();
                loadRoutes();
            } else {
                showError("Route could not be deleted.");
            }
        } catch (Exception e) {
            showError("Error deleting route: " + e.getMessage());
        }
    }

    private Route readForm(int routeId) {
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        if (source.isEmpty() || destination.isEmpty()
                || distanceField.getText().trim().isEmpty()
                || fareField.getText().trim().isEmpty()) {
            showError("Please fill in all fields.");
            return null;
        }

        if (source.equalsIgnoreCase(destination)) {
            showError("Source and destination cannot be the same.");
            return null;
        }

        double distance = Double.parseDouble(distanceField.getText().trim());
        double fare = Double.parseDouble(fareField.getText().trim());

        if (!Double.isFinite(distance) || !Double.isFinite(fare)
                || distance <= 0 || fare <= 0) {
            showError("Distance and fare must be positive numbers.");
            return null;
        }

        return new Route(routeId, source, destination, distance, fare);
    }

    private void clearForm() {
        sourceField.setText("");
        destinationField.setText("");
        distanceField.setText("");
        fareField.setText("");

        selectedRouteId = -1;
        routeTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
