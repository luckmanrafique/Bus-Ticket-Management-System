
package ui;

import dao.TicketDAO;
import model.Ticket;
import util.TicketPDFGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class SearchTicketPanel extends JPanel {

    private final TicketDAO ticketDAO = new TicketDAO();

    private JTextField phoneField;
    private JTable ticketTable;
    private DefaultTableModel tableModel;

    private List<Ticket> searchedTickets;

    public SearchTicketPanel() {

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

        JLabel title = new JLabel("Search Passenger Tickets");
        title.setFont(new Font("Times New Roman", Font.BOLD, 22));
        title.setForeground(new Color(20, 39, 70));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);

        phoneField = new JTextField(20);
        phoneField.setFont(new Font("Times New Roman", Font.PLAIN, 14));

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);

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
                "Departure",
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
        ticketTable.setFont(new Font("Times New Roman", Font.PLAIN, 12));
        ticketTable.getTableHeader().setFont(
                new Font("Times New Roman", Font.BOLD, 12)
        );

        ticketTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        ticketTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {
                130, 140, 110, 100, 180,
                100, 90, 100, 90, 100
        };

        for (int i = 0; i < widths.length; i++) {
            ticketTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        return new JScrollPane(ticketTable);
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        panel.setBackground(new Color(245, 247, 250));

        JButton pdfButton = new JButton("View / Reprint PDF");

        pdfButton.setBackground(new Color(184, 212, 245));
        pdfButton.setForeground(Color.WHITE);
        pdfButton.setFocusPainted(false);

        pdfButton.addActionListener(e -> openTicketPDF());

        panel.add(pdfButton);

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
                    ticket.getDepartureTime(),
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

    private void openTicketPDF() {

        int selectedRow = ticketTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a ticket first."
            );
            return;
        }

        Ticket selectedTicket = searchedTickets.get(
                ticketTable.convertRowIndexToModel(selectedRow)
        );

        try {
            File pdfFile = new TicketPDFGenerator()
                    .generateTicket(selectedTicket.getTicketNumber());

            JOptionPane.showMessageDialog(
                    this,
                    "Ticket PDF opened successfully!"
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to generate ticket PDF:\n" + e.getMessage(),
                    "PDF Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
