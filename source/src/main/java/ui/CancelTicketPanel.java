
package ui;

import dao.TicketDAO;
import dao.CancellationDAO;
import model.Ticket;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CancelTicketPanel extends JPanel {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final CancellationDAO cancellationDAO = new CancellationDAO();
    private final User currentUser;

    private JTextField phoneField;
    private JTextArea reasonArea;
    private JTable ticketTable;
    private DefaultTableModel tableModel;

    private List<Ticket> searchedTickets;

    public CancelTicketPanel(User currentUser) {

        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        util.BlackText.apply(this);
    }

    private JPanel createTopPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Cancel Passenger Ticket");
        title.setFont(new Font("Times New Roman", Font.BOLD, 22));
        title.setForeground(new Color(20, 39, 70));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);

        phoneField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);

        searchButton.addActionListener(e -> searchTickets());
        phoneField.addActionListener(e -> searchTickets());

        searchPanel.add(new JLabel("Passenger Phone:"));
        searchPanel.add(phoneField);
        searchPanel.add(searchButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);

        return panel;
    }

    private JScrollPane createTablePanel() {

        String[] columns = {
                "Ticket Number",
                "Passenger",
                "Phone",
                "Bus Number",
                "Route",
                "Journey Date",
                "Seats",
                "Amount",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ticketTable = new JTable(tableModel);
        ticketTable.setRowHeight(30);
        ticketTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        ticketTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {
                130, 140, 110, 100, 180,
                110, 100, 90, 100
        };

        for (int i = 0; i < widths.length; i++) {
            ticketTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        return new JScrollPane(ticketTable);
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(245, 247, 250));

        reasonArea = new JTextArea(3, 30);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBorder(
                BorderFactory.createTitledBorder("Cancellation Reason")
        );

        JButton cancelButton = new JButton("Cancel Selected Ticket");
        cancelButton.setBackground(new Color(231, 76, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);

        cancelButton.addActionListener(e -> cancelSelectedTicket());

        panel.add(new JScrollPane(reasonArea), BorderLayout.CENTER);
        panel.add(cancelButton, BorderLayout.SOUTH);

        return panel;
    }

    private void searchTickets() {

        String phone = phoneField.getText().trim();

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter passenger phone number."
            );
            return;
        }

        searchedTickets = ticketDAO.searchTicketsByPhone(phone);
        tableModel.setRowCount(0);

        for (Ticket ticket : searchedTickets) {

            Object[] row = {
                    ticket.getTicketNumber(),
                    ticket.getCustomerName(),
                    ticket.getPhone(),
                    ticket.getBusNumber(),
                    ticket.getSource() + " - " + ticket.getDestination(),
                    ticket.getJourneyDate(),
                    ticket.getSeatNumbers(),
                    "BDT " + ticket.getTotalAmount(),
                    ticket.getBookingStatus()
            };

            tableModel.addRow(row);
        }

        if (searchedTickets.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No tickets found for this phone number."
            );
        }
    }

    private void cancelSelectedTicket() {

        int selectedRow = ticketTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a ticket first."
            );
            return;
        }

        int modelRow = ticketTable.convertRowIndexToModel(selectedRow);

        Ticket ticket = searchedTickets.get(modelRow);

        if (!"CONFIRMED".equals(ticket.getBookingStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only confirmed tickets can be cancelled."
            );
            return;
        }

        String reason = reasonArea.getText().trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a cancellation reason."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel ticket "
                        + ticket.getTicketNumber() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = cancellationDAO.cancelTicket(
                getBookingId(ticket.getTicketNumber()),
                currentUser.getUserID(),
                reason
        );

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ticket cancelled successfully!"
            );

            reasonArea.setText("");
            searchTickets();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to cancel ticket. Please check the console.",
                    "Cancellation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int getBookingId(String ticketNumber) {

        String sql = """
                SELECT booking_id
                FROM bookings
                WHERE ticket_number = ?
                """;

        try (java.sql.Connection con =
                     config.DatabaseConnection.getConnection();
             java.sql.PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, ticketNumber);

            try (java.sql.ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("booking_id");
                }
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }
}
