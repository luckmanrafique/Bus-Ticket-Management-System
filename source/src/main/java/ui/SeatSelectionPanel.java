
package ui;

import config.DatabaseConnection;
import dao.BookingDAO;
import dao.SeatDAO;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import model.Seat;
import model.User;

public class SeatSelectionPanel extends JPanel {
    private final String dFont="Times New Roman";
    private final SeatDAO seatDAO = new SeatDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final User currentUser;

    private JTextField customerNameField;
    private JTextField phoneField;
    private JComboBox<String> paymentMethodCombo;
    private JLabel fareLabel;
    private JButton confirmBookingButton;

    private JComboBox<TripItem> tripCombo;
    private JPanel seatPanel;
    private JLabel selectedSeatsLabel;

    private final Map<String, JButton> seatButtons = new HashMap<>();
    private final Set<String> selectedSeats = new LinkedHashSet<>();

    private final Color AVAILABLE = Color.WHITE;
    private final Color SELECTED = new Color(52, 152, 219);
    private final Color BOOKED = new Color(231, 76, 60);

    public SeatSelectionPanel(User currentUser) {

        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createSeatArea(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.EAST);

        // Refresh trips and seats each time this screen is opened
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                loadTrips();
            }
        });

        loadTrips();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JLabel title = new JLabel("Seat Selection");
        title.setFont(new Font(dFont, Font.BOLD, 24));

        tripCombo = new JComboBox<>();
        tripCombo.setPreferredSize(new Dimension(350, 35));

        tripCombo.addActionListener(e -> loadSeats());

        JPanel selectionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        selectionPanel.setOpaque(false);
        selectionPanel.add(new JLabel("Select Trip:"));
        selectionPanel.add(tripCombo);

        panel.add(title, BorderLayout.WEST);
        panel.add(selectionPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createBottomPanel() {

        customerNameField = new JTextField();
        phoneField = new JTextField();
        paymentMethodCombo = new JComboBox<>(
                new String[]{"CASH", "CARD", "MOBILE_BANKING"}
        );

        selectedSeatsLabel = new JLabel("Selected Seats: None");
        selectedSeatsLabel.setFont(new Font(dFont, Font.BOLD, 14));
        fareLabel = new JLabel("Total Fare: BDT 0.00");
        fareLabel.setFont(new Font(dFont, Font.BOLD, 18));

        confirmBookingButton = new JButton("Confirm Booking");
        confirmBookingButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        confirmBookingButton.setFont(new Font(dFont, Font.BOLD, 16));
        confirmBookingButton.setBackground(new Color(39, 174, 96));
        confirmBookingButton.setForeground(Color.WHITE);
        confirmBookingButton.setOpaque(true);
        confirmBookingButton.setFocusPainted(false);
        confirmBookingButton.setBorder(BorderFactory.createEmptyBorder(11, 10, 11, 10));
        confirmBookingButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmBookingButton.addActionListener(e -> confirmBooking());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Passenger Information"),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComponent[] items = {
                new JLabel("Passenger Name"), customerNameField,
                new JLabel("Phone Number"), phoneField,
                new JLabel("Payment Method"), paymentMethodCombo,
                selectedSeatsLabel, fareLabel, confirmBookingButton
        };
        for (JComponent item : items) {
            boolean label = item instanceof JLabel;
            gbc.insets = new Insets(label ? 8 : 2, 0, 2, 0);
            gbc.ipady = label || item instanceof JButton ? 0 : 8;
            form.add(item, gbc);
        }

        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(Box.createGlue(), gbc);

        form.setPreferredSize(new Dimension(280, 0));
        return form;
    }

    private JPanel createLegend(Color color, String text) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setOpaque(false);

        JLabel colorBox = new JLabel("    ");
        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        panel.add(colorBox);
        panel.add(new JLabel(text));
        return panel;
    }

    private void loadTrips() {

        TripItem previous = (TripItem) tripCombo.getSelectedItem();
        tripCombo.removeAllItems();

        String sql = """
                SELECT t.trip_id, b.bus_number,
                       r.source, r.destination,
                       t.departure_date, t.departure_time
                FROM trips t
                JOIN buses b ON t.bus_id = b.bus_id
                JOIN routes r ON t.route_id = r.route_id
                WHERE t.trip_status = 'SCHEDULED'
                AND t.departure_date >= CURDATE()
                ORDER BY t.departure_date, t.departure_time
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String tripName = rs.getString("bus_number")
                        + " | "
                        + rs.getString("source")
                        + " → "
                        + rs.getString("destination")
                        + " | "
                        + rs.getDate("departure_date")
                        + " "
                        + rs.getTime("departure_time");

                tripCombo.addItem(
                        new TripItem(
                                rs.getInt("trip_id"),
                                tripName
                        )
                );
            }

        } catch (SQLException e) {
            showError("Unable to load trips: " + e.getMessage());
        }

        for (int i = 0; previous != null && i < tripCombo.getItemCount(); i++) {
            if (tripCombo.getItemAt(i).getId() == previous.getId()) {
                tripCombo.setSelectedIndex(i);
            }
        }

        if (tripCombo.getItemCount() == 0) {
            clearSeatLayout();
        }
    }



    private void loadSeats() {

        TripItem trip = (TripItem) tripCombo.getSelectedItem();

        if (trip == null) {
            clearSeatLayout();
            return;
        }

        selectedSeats.clear();
        seatButtons.clear();
        seatPanel.removeAll();

        List<Seat> seats = seatDAO.getSeatsForTrip(trip.getId());

        Map<String, Seat> seatMap = new HashMap<>();

        for (Seat seat : seats) {
            seatMap.put(seat.getSeatNumber(), seat);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);

        for (Seat seat : seats) {
            String number = seat.getSeatNumber();
            int row = number.charAt(0) - 'A';
            int col = Integer.parseInt(number.substring(1)) - 1;
            boolean fiveAcross = seatMap.containsKey(number.charAt(0) + "5");
            int x = (!fiveAcross && col >= 2) ? col + 1 : col;
            addSeat(number, x, row, gbc, seatMap);
        }

        seatPanel.revalidate();
        seatPanel.repaint();

        updateSelectedSeatsLabel();
    }




    private void addSeat(
            String seatNumber,
            int x,
            int y,
            GridBagConstraints gbc,
            Map<String, Seat> seatMap
    ) {

        Seat seat = seatMap.get(seatNumber);

        if (seat == null) {
            return;
        }

        JButton button = new JButton(seatNumber);
        // Basic UI so seat colours also show with the Windows look and feel
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        Dimension seatSize = new Dimension(62, 28);

        button.setPreferredSize(seatSize);
        button.setMinimumSize(seatSize);
        button.setMaximumSize(seatSize);

        button.setFont(new Font(dFont, Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
                BorderFactory.createLineBorder(Color.GRAY)
        );

        if (seat.isBooked()) {

            button.setBackground(BOOKED);
            button.setForeground(Color.WHITE);
            button.setEnabled(false);

        } else {

            button.setBackground(AVAILABLE);
            button.setForeground(Color.BLACK);

            button.addActionListener(
                    e -> toggleSeat(seatNumber)
            );
        }

        seatButtons.put(seatNumber, button);

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        seatPanel.add(button, gbc);
    }

    private JPanel createSeatArea() {

        JPanel outerPanel = new JPanel(new BorderLayout());

        outerPanel.setBackground(Color.WHITE);
        outerPanel.setBorder(
                BorderFactory.createTitledBorder("Bus Seat Layout")
        );

        JPanel frontPanel = new JPanel(
                new GridLayout(1, 3, 10, 0)
        );

        frontPanel.setBackground(Color.WHITE);
        frontPanel.setBorder(
                BorderFactory.createEmptyBorder(8, 20, 4, 20)
        );

        JLabel entryLabel = new JLabel(
                "ENTRY",
                SwingConstants.CENTER
        );

        entryLabel.setOpaque(true);
        entryLabel.setBackground(new Color(230, 230, 230));
        entryLabel.setFont(new Font(dFont, Font.BOLD, 13));

        JLabel frontLabel = new JLabel(
                "FRONT",
                SwingConstants.CENTER
        );

        frontLabel.setFont(new Font(dFont, Font.BOLD, 16));

        frontPanel.add(entryLabel);
        frontPanel.add(frontLabel);
        frontPanel.add(new JLabel(""));

        seatPanel = new JPanel(new GridBagLayout());

        seatPanel.setBackground(Color.WHITE);
        seatPanel.setBorder(
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 6));
        legend.setOpaque(false);
        legend.add(createLegend(AVAILABLE, "Available"));
        legend.add(createLegend(SELECTED, "Selected"));
        legend.add(createLegend(BOOKED, "Booked"));
        outerPanel.add(legend, BorderLayout.SOUTH);

        outerPanel.add(frontPanel, BorderLayout.NORTH);
        JScrollPane seatScroll = new JScrollPane(seatPanel);
        seatScroll.setBorder(null);
        seatScroll.getVerticalScrollBar().setUnitIncrement(16);
        outerPanel.add(seatScroll, BorderLayout.CENTER);

        return outerPanel;
    }


    private void toggleSeat(String seatNumber) {

        JButton button = seatButtons.get(seatNumber);

        if (selectedSeats.contains(seatNumber)) {

            selectedSeats.remove(seatNumber);

            button.setBackground(AVAILABLE);
            button.setForeground(Color.BLACK);

        } else {

            selectedSeats.add(seatNumber);

            button.setBackground(SELECTED);
            button.setForeground(Color.WHITE);
        }

        updateSelectedSeatsLabel();
    }

    private void updateSelectedSeatsLabel() {

        if (selectedSeats.isEmpty()) {

            selectedSeatsLabel.setText(
                    "Selected Seats: None"
            );

        } else {

            selectedSeatsLabel.setText(
                    "Selected Seats: "
                            + String.join(", ", selectedSeats)
            );
        }

        updateFare();
    }

    private void updateFare() {

        TripItem trip = (TripItem) tripCombo.getSelectedItem();

        if (trip == null || selectedSeats.isEmpty()) {

            fareLabel.setText("Total Fare: BDT 0.00");
            return;
        }

        String sql = """
                SELECT r.fare
                FROM trips t
                JOIN routes r ON t.route_id = r.route_id
                WHERE t.trip_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trip.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    double fare = rs.getDouble("fare");

                    double total = fare * selectedSeats.size();

                    fareLabel.setText(
                            String.format(
                                    "Total Fare: BDT %.2f",
                                    total
                            )
                    );
                }
            }

        } catch (SQLException e) {
            showError(
                    "Unable to calculate fare: " + e.getMessage()
            );
        }
    }

    private void clearSeatLayout() {

        selectedSeats.clear();
        seatButtons.clear();

        if (seatPanel != null) {

            seatPanel.removeAll();
            seatPanel.revalidate();
            seatPanel.repaint();
        }

        if (selectedSeatsLabel != null) {
            updateSelectedSeatsLabel();
        }
    }

    private void confirmBooking() {

        TripItem trip = (TripItem) tripCombo.getSelectedItem();

        if (trip == null) {
            showError("Please select a trip.");
            return;
        }

        if (selectedSeats.isEmpty()) {
            showError("Please select at least one seat.");
            return;
        }

        String customerName = customerNameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (customerName.isEmpty() || phone.isEmpty()) {
            showError(
                    "Please enter passenger name and phone number."
            );
            return;
        }

        if (!phone.matches("[0-9+\\- ]{7,20}")) {
            showError("Please enter a valid phone number.");
            return;
        }

        List<String> seatsToBook =
                new ArrayList<>(selectedSeats);

        String paymentMethod =
                (String) paymentMethodCombo.getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Passenger: " + customerName +
                        "\nPhone: " + phone +
                        "\nSeats: " + String.join(", ", seatsToBook) +
                        "\nPayment: " + paymentMethod +
                        "\n\nConfirm this booking?",
                "Confirm Ticket Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = bookingDAO.createBooking(
                trip.getId(),
                customerName,
                phone,
                seatsToBook,
                currentUser.getUserID(),
                paymentMethod
        );

        if (success) {

            try {

                String ticketNumber =
                        bookingDAO.getLatestTicketNumber(
                                currentUser.getUserID()
                        );

                if (ticketNumber == null) {
                    throw new Exception(
                            "Unable to retrieve ticket number."
                    );
                }

                util.TicketPDFGenerator generator =
                        new util.TicketPDFGenerator();

                generator.generateTicket(ticketNumber);

                JOptionPane.showMessageDialog(
                        this,
                        "Booking successful!\nPDF ticket generated.",
                        "Booking Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Booking successful, but PDF generation failed:\n"
                                + ex.getMessage(),
                        "PDF Generation Error",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            customerNameField.setText("");
            phoneField.setText("");
            selectedSeats.clear();

            loadSeats();

        } else {

            showError(
                    "Booking failed. Please check seat availability and try again."
            );

            loadSeats();
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class TripItem {

        private final int id;
        private final String name;

        public TripItem(int id, String name) {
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
