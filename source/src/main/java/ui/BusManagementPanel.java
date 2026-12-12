package ui;

import dao.BusDAO;
import model.Bus;

import javax.print.attribute.standard.MediaSize;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BusManagementPanel extends JPanel {
    private final String dFont="Times New Roman";
    private final Color NAVY=new Color(20,39,70);
    private final Color BACKGROUND=new Color(245,247,250);
    private final Color WHITE=Color.WHITE;
    private final Color GRAY=Color.GRAY;
    private final Color BLACK=Color.BLACK;
    private final BusDAO busDAO = new BusDAO();

    private JTable busTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton statusButton;
    private JButton refreshButton;

    public BusManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(WHITE);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        createHeader();
        createTable();
        createButtons();

        loadBuses();
    }

    // Header and search section
    private void createHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout(10, 15));
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Bus Management");
        title.setFont(new Font(dFont, Font.BOLD, 27));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("Add, update and manage your buses");
        subtitle.setFont(new Font(dFont, Font.PLAIN, 14));
        subtitle.setForeground(GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Bus:");
        searchLabel.setFont(new Font(dFont, Font.BOLD, 13));

        searchField = new JTextField();
        searchField.setFont(new Font(dFont, Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(250, 38));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        headerPanel.add(titlePanel, BorderLayout.NORTH);
        headerPanel.add(searchPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        searchBuses();
                    }

                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        searchBuses();
                    }

                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        searchBuses();
                    }
                }
        );
    }

    // Bus table
    private void createTable() {

        String[] columns = {
                "Bus ID",
                "Bus Name",
                "Registration Number",
                "Bus Type",
                "Seat Capacity",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        busTable = new JTable(tableModel);

        busTable.setFont(new Font(dFont, Font.PLAIN, 13));
        busTable.setRowHeight(35);
        busTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        busTable.setGridColor(WHITE);

        busTable.getTableHeader().setFont(
                new Font(dFont, Font.BOLD, 13)
        );

        busTable.getTableHeader().setBackground(NAVY);

        busTable.getTableHeader().setForeground(BLACK);

        JScrollPane scrollPane = new JScrollPane(busTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(215, 220, 230)
        ));

        add(scrollPane, BorderLayout.CENTER);
    }

    // Action buttons
    private void createButtons() {

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 10)
        );

        buttonPanel.setOpaque(false);

        addButton = createButton("ADD BUS", new Color(20, 120, 80));
        editButton = createButton("EDIT BUS", new Color(35, 90, 160));
        deleteButton = createButton("DELETE BUS", new Color(180, 55, 55));
        statusButton = createButton("ACTIVATE / DEACTIVATE", new Color(190, 125, 30));
        statusButton.setPreferredSize(new Dimension(220, 38));
        refreshButton = createButton("REFRESH", new Color(80, 90, 105));

        addButton.addActionListener(e -> addBus());
        editButton.addActionListener(e -> editBus());
        deleteButton.addActionListener(e -> deleteBus());
        statusButton.addActionListener(e -> changeBusStatus());
        refreshButton.addActionListener(e -> loadBuses());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(statusButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font(dFont, Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(NAVY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 38));

        return button;
    }

    // Load all buses
    private void loadBuses() {

        tableModel.setRowCount(0);

        List<Bus> buses = busDAO.getAllBuses();

        for (Bus bus : buses) {
            addBusToTable(bus);
        }
    }

    private void addBusToTable(Bus bus) {

        tableModel.addRow(new Object[]{
                bus.getBusId(),
                bus.getBusName(),
                bus.getBusNumber(),
                bus.getBusType(),
                bus.getSeatCapacity(),
                bus.getStatus()
        });
    }

    // Search buses
    private void searchBuses() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        List<Bus> buses;

        if (keyword.isEmpty()) {
            buses = busDAO.getAllBuses();
        } else {
            buses = busDAO.searchBuses(keyword);
        }

        for (Bus bus : buses) {
            addBusToTable(bus);
        }
    }

    // Add bus
    private void addBus() {

        JTextField nameField = new JTextField();
        JTextField numberField = new JTextField();

        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{"AC", "NON-AC", "SLEEPER", "BUSINESS CLASS"}
        );

        JSpinner capacitySpinner = new JSpinner(
                new SpinnerNumberModel(45, 1, 100, 1)
        );

        Object[] fields = {
                "Bus Name:", nameField,
                "Registration Number:", numberField,
                "Bus Type:", typeBox,
                "Seat Capacity:", capacitySpinner
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add New Bus",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String number = numberField.getText().trim();
        String type = (String) typeBox.getSelectedItem();
        int capacity = (int) capacitySpinner.getValue();

        if (name.isEmpty() || number.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields!",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Bus bus = new Bus(
                0,
                name,
                number,
                type,
                capacity,
                "ACTIVE"
        );

        if (busDAO.addBus(bus)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bus added successfully!"
            );

            loadBuses();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not add bus. Check the registration number and database console.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Edit bus
    private void editBus() {

        int selectedRow = busTable.getSelectedRow();

        if (selectedRow == -1) {
            showSelectMessage();
            return;
        }

        int busId = (int) tableModel.getValueAt(selectedRow, 0);

        String oldName = tableModel.getValueAt(selectedRow, 1).toString();
        String oldNumber = tableModel.getValueAt(selectedRow, 2).toString();
        String oldType = tableModel.getValueAt(selectedRow, 3).toString();
        int oldCapacity = (int) tableModel.getValueAt(selectedRow, 4);

        JTextField nameField = new JTextField(oldName);
        JTextField numberField = new JTextField(oldNumber);

        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{"AC", "NON-AC", "SLEEPER", "BUSINESS CLASS"}
        );

        typeBox.setSelectedItem(oldType);

        JSpinner capacitySpinner = new JSpinner(
                new SpinnerNumberModel(oldCapacity, 1, 100, 1)
        );

        Object[] fields = {
                "Bus Name:", nameField,
                "Registration Number:", numberField,
                "Bus Type:", typeBox,
                "Seat Capacity:", capacitySpinner
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Edit Bus",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String number = numberField.getText().trim();

        if (name.isEmpty() || number.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bus name and registration number are required!"
            );
            return;
        }

        Bus bus = new Bus(
                busId,
                name,
                number,
                (String) typeBox.getSelectedItem(),
                (int) capacitySpinner.getValue(),
                tableModel.getValueAt(selectedRow, 5).toString()
        );

        if (busDAO.updateBus(bus)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bus information updated successfully!"
            );

            loadBuses();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update bus. Check the database console.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Delete bus
    private void deleteBus() {

        int selectedRow = busTable.getSelectedRow();

        if (selectedRow == -1) {
            showSelectMessage();
            return;
        }

        int busId = (int) tableModel.getValueAt(selectedRow, 0);

        String busName = tableModel.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + busName + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (busDAO.deleteBus(busId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Bus deleted successfully!"
                );

                loadBuses();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not delete bus. It may be linked to existing trips or bookings.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Activate or deactivate bus
    private void changeBusStatus() {

        int selectedRow = busTable.getSelectedRow();

        if (selectedRow == -1) {
            showSelectMessage();
            return;
        }

        int busId = (int) tableModel.getValueAt(selectedRow, 0);

        String currentStatus = tableModel.getValueAt(selectedRow, 5).toString();

        String newStatus = currentStatus.equals("ACTIVE")
                ? "INACTIVE"
                : "ACTIVE";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Change bus status to " + newStatus + "?",
                "Confirm Status Change",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (busDAO.updateBusStatus(busId, newStatus)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Bus status updated successfully!"
                );

                loadBuses();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update bus status."
                );
            }
        }
    }

    private void showSelectMessage() {

        JOptionPane.showMessageDialog(
                this,
                "Please select a bus from the table first!",
                "No Bus Selected",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
