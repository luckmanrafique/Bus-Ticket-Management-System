
package ui;

import dao.ReportDAO;
import model.ReportSummary;
import java.util.Map;
import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class ReportsPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();
    private MonthlyRevenueChart monthlyRevenueChart;
    private JLabel totalBookingsValue;
    private JLabel confirmedBookingsValue;
    private JLabel cancelledBookingsValue;
    private JLabel totalRevenueValue;

    private JLabel todayBookingsValue;
    private JLabel todayRevenueValue;

    private JLabel monthlyBookingsValue;
    private JLabel monthlyRevenueValue;

    public ReportsPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));

        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadReportData();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Reports & Analytics");

        title.setFont(new Font("Times New Roman", Font.BOLD, 26));
        title.setForeground(new Color(20, 39, 70));

        JButton refreshButton = new JButton("Refresh Reports");

        refreshButton.addActionListener(e -> loadReportData());

        panel.add(title, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createMainContent() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));

        mainPanel.add(createDashboard(), BorderLayout.NORTH);

        JPanel chartContainer = new JPanel(new BorderLayout(10, 10));
        chartContainer.setBackground(new Color(245, 247, 250));

        JLabel chartTitle = new JLabel("Monthly Revenue Overview");

        chartTitle.setFont(new Font("Times New Roman", Font.BOLD, 18));
        chartTitle.setForeground(new Color(20, 39, 70));

        monthlyRevenueChart = new MonthlyRevenueChart();

        chartContainer.add(chartTitle, BorderLayout.NORTH);
        chartContainer.add(monthlyRevenueChart, BorderLayout.CENTER);

        mainPanel.add(chartContainer, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new GridLayout(2, 1, 15, 15));
        panel.setPreferredSize(new Dimension(1000, 300));
        panel.setBackground(new Color(245, 247, 250));

        JPanel bookingPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        bookingPanel.setBackground(new Color(245, 247, 250));

        totalBookingsValue = createValueLabel();
        confirmedBookingsValue = createValueLabel();
        cancelledBookingsValue = createValueLabel();
        totalRevenueValue = createValueLabel();

        bookingPanel.add(createCard(
                "Total Bookings",
                totalBookingsValue
        ));

        bookingPanel.add(createCard(
                "Confirmed Bookings",
                confirmedBookingsValue
        ));

        bookingPanel.add(createCard(
                "Cancelled Bookings",
                cancelledBookingsValue
        ));

        bookingPanel.add(createCard(
                "Total Revenue",
                totalRevenueValue
        ));

        JPanel periodPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        periodPanel.setBackground(new Color(245, 247, 250));

        todayBookingsValue = createValueLabel();
        todayRevenueValue = createValueLabel();

        monthlyBookingsValue = createValueLabel();
        monthlyRevenueValue = createValueLabel();

        periodPanel.add(createCard(
                "Today's Bookings",
                todayBookingsValue
        ));

        periodPanel.add(createCard(
                "Today's Revenue",
                todayRevenueValue
        ));

        periodPanel.add(createCard(
                "This Month's Bookings",
                monthlyBookingsValue
        ));

        periodPanel.add(createCard(
                "This Month's Revenue",
                monthlyRevenueValue
        ));

        panel.add(bookingPanel);
        panel.add(periodPanel);

        return panel;
    }

    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(10, 15));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 15, 20, 15
                        )
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Times New Roman", Font.BOLD, 14)
        );

        titleLabel.setForeground(new Color(90, 100, 110));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");

        label.setFont(
                new Font("Times New Roman", Font.BOLD, 25)
        );

        label.setForeground(new Color(20, 39, 70));

        return label;
    }

    private void loadReportData() {

        ReportSummary report = reportDAO.getReportSummary();

        NumberFormat currencyFormat =
                NumberFormat.getNumberInstance(Locale.US);

        currencyFormat.setMinimumFractionDigits(2);
        currencyFormat.setMaximumFractionDigits(2);

        totalBookingsValue.setText(
                String.valueOf(report.getTotalBookings())
        );

        confirmedBookingsValue.setText(
                String.valueOf(report.getConfirmedBookings())
        );

        cancelledBookingsValue.setText(
                String.valueOf(report.getCancelledBookings())
        );

        totalRevenueValue.setText(
                "BDT " + currencyFormat.format(report.getTotalRevenue())
        );

        todayBookingsValue.setText(
                String.valueOf(report.getTodayBookings())
        );

        todayRevenueValue.setText(
                "BDT " + currencyFormat.format(report.getTodayRevenue())
        );

        monthlyBookingsValue.setText(
                String.valueOf(report.getMonthlyBookings())
        );

        monthlyRevenueValue.setText(
                "BDT " + currencyFormat.format(report.getMonthlyRevenue())
        );
        Map<String, Double> monthlyRevenue =
                reportDAO.getMonthlyRevenue();

        monthlyRevenueChart.setRevenueData(monthlyRevenue);
    }
}
