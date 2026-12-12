package ui;

import dao.BookingDAO;
import model.Booking;
import model.User;
import util.TicketPDFGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyBookingsPanel extends JPanel {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final User currentUser;

    private JTextField phoneField;
    private JComboBox<String> statusCombo;
    private JTable bookingTable;
    private DefaultTableModel tableModel;

    private List<Booking> bookings;

    public MyBookingsPanel(User currentUser) {

        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadBookings();
    }

    private JPanel createTopPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("My Bookings");
        title.setFont(new Font("Times New Roman", Font.BOLD, 24));
        title.setForeground(new Color(20, 39, 70));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        searchPanel.setBackground(new Color(245, 247, 250));

        phoneField = new JTextField(15);

        statusCombo = new JComboBox<>(
                new String[]{"ALL", "CONFIRMED", "CANCELLED"}
        );

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> loadBookings());

        refreshButton.addActionListener(e -> {
            phoneField.setText("");
            statusCombo.setSelectedItem("ALL");
            loadBookings();
        });

        searchPanel.add(new JLabel("Passenger Phone:"));
        searchPanel.add(phoneField);
        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(statusCombo);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {
                "Booking ID",
                "Ticket Number",
                "Passenger",
                "Phone",
                "Bus",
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

        bookingTable = new JTable(tableModel);
        bookingTable.setRowHeight(30);
        bookingTable.setFont(new Font("Times New Roman", Font.PLAIN, 12));

        bookingTable.getTableHeader().setFont(
                new Font("Times New Roman", Font.BOLD, 12)
        );

        bookingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(bookingTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        panel.setBackground(new Color(245, 247, 250));

        JButton detailsButton = new JButton("View Details");
        JButton pdfButton = new JButton("Generate / Reprint PDF");

        detailsButton.addActionListener(e -> showBookingDetails());
        pdfButton.addActionListener(e -> generatePDF());

        panel.add(detailsButton);
        panel.add(pdfButton);

        return panel;
    }

    private void loadBookings() {

        String phone = phoneField.getText().trim();
        String status = (String) statusCombo.getSelectedItem();

        bookings = bookingDAO.getStaffBookings(
                currentUser.getUserID(),
                phone,
                status
        );

        tableModel.setRowCount(0);

        for (Booking booking : bookings) {

            tableModel.addRow(new Object[]{
                    booking.getBookingId(),
                    booking.getTicketNumber(),
                    booking.getCustomerName(),
                    booking.getPhone(),
                    booking.getBusNumber(),
                    booking.getSource() + " - " + booking.getDestination(),
                    booking.getJourneyDate(),
                    booking.getSeatNumbers(),
                    String.format("%.2f", booking.getTotalAmount()),
                    booking.getBookingStatus()
            });
        }
    }

    private Booking getSelectedBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a booking first."
            );

            return null;
        }

        return bookings.get(
                bookingTable.convertRowIndexToModel(selectedRow)
        );
    }

    private void showBookingDetails() {

        Booking booking = getSelectedBooking();

        if (booking == null) {
            return;
        }

        String details = """
                Booking ID: %s
                Ticket Number: %s

                Passenger: %s
                Phone: %s

                Bus Number: %s
                Route: %s to %s

                Journey Date: %s
                Departure Time: %s

                Seat Count: %s
                Seat Numbers: %s

                Total Amount: %.2f
                Booking Status: %s

                Booked By: %s
                Booking Time: %s
                """.formatted(
                booking.getBookingId(),
                booking.getTicketNumber(),
                booking.getCustomerName(),
                booking.getPhone(),
                booking.getBusNumber(),
                booking.getSource(),
                booking.getDestination(),
                booking.getJourneyDate(),
                booking.getDepartureTime(),
                booking.getSeatCount(),
                booking.getSeatNumbers(),
                booking.getTotalAmount(),
                booking.getBookingStatus(),
                booking.getBookedBy(),
                booking.getBookingTime()
        );

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Times New Roman", Font.PLAIN, 13));
        textArea.setBackground(new Color(245, 247, 250));
        textArea.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(textArea),
                "Booking Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void generatePDF() {

        Booking booking = getSelectedBooking();

        if (booking == null) {
            return;
        }

        try {

            new TicketPDFGenerator().generateTicket(
                    booking.getTicketNumber()
            );

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to generate ticket PDF: " + e.getMessage(),
                    "PDF Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
