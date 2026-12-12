
package ui;

import dao.CancellationDAO;
import model.Cancellation;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CancellationHistoryPanel extends JPanel {

    private final CancellationDAO cancellationDAO = new CancellationDAO();
    private final User currentUser;
    private final boolean adminView;

    private JTextField phoneField;
    private JTable historyTable;
    private DefaultTableModel tableModel;

    public CancellationHistoryPanel(User currentUser, boolean adminView) {

        this.currentUser = currentUser;
        this.adminView = adminView;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadHistory();
    }

    private JPanel createTopPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                adminView ? "All Cancellation History" : "My Cancellation History"
        );

        title.setFont(new Font("Times New Roman", Font.BOLD, 22));
        title.setForeground(new Color(20, 39, 70));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);

        phoneField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> loadHistory());
        refreshButton.addActionListener(e -> {
            phoneField.setText("");
            loadHistory();
        });

        searchPanel.add(new JLabel("Passenger Phone:"));
        searchPanel.add(phoneField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        phoneField.addActionListener(e -> loadHistory());

        panel.add(title, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);

        return panel;
    }

    private JScrollPane createTablePanel() {

        String[] columns = {
                "Cancellation ID",
                "Ticket Number",
                "Passenger",
                "Phone",
                "Seats",
                "Reason",
                "Cancelled By",
                "Cancelled At"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(30);
        historyTable.setFont(new Font("Times New Roman", Font.PLAIN, 12));

        historyTable.getTableHeader().setFont(
                new Font("Times New Roman", Font.BOLD, 12)
        );

        historyTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {
                110, 150, 140, 120, 100, 200, 140, 160
        };

        for (int i = 0; i < widths.length; i++) {
            historyTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        return new JScrollPane(historyTable);
    }

    private void loadHistory() {

        String phone = phoneField.getText().trim();

        List<Cancellation> cancellations;

        if (adminView) {
            cancellations = cancellationDAO.getAllCancellations();
        } else {
            cancellations = cancellationDAO.getStaffCancellations(
                    currentUser.getUserID(),
                    phone
            );
        }

        tableModel.setRowCount(0);

        for (Cancellation cancellation : cancellations) {

            if (!phone.isEmpty() && adminView
                    && !cancellation.getPhone().contains(phone)) {
                continue;
            }

            Object[] row = {
                    cancellation.getCancellationId(),
                    cancellation.getTicketNumber(),
                    cancellation.getCustomerName(),
                    cancellation.getPhone(),
                    cancellation.getSeatNumbers(),
                    cancellation.getCancellationReason(),
                    cancellation.getCancelledBy(),
                    cancellation.getCancelledAt()
            };

            tableModel.addRow(row);
        }
    }
}
