
package model;

public class ReportSummary {

    private int totalBookings;
    private int confirmedBookings;
    private int cancelledBookings;
    private double totalRevenue;

    private int todayBookings;
    private double todayRevenue;

    private int monthlyBookings;
    private double monthlyRevenue;

    public ReportSummary(
            int totalBookings,
            int confirmedBookings,
            int cancelledBookings,
            double totalRevenue,
            int todayBookings,
            double todayRevenue,
            int monthlyBookings,
            double monthlyRevenue
    ) {
        this.totalBookings = totalBookings;
        this.confirmedBookings = confirmedBookings;
        this.cancelledBookings = cancelledBookings;
        this.totalRevenue = totalRevenue;
        this.todayBookings = todayBookings;
        this.todayRevenue = todayRevenue;
        this.monthlyBookings = monthlyBookings;
        this.monthlyRevenue = monthlyRevenue;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public int getConfirmedBookings() {
        return confirmedBookings;
    }

    public int getCancelledBookings() {
        return cancelledBookings;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public int getTodayBookings() {
        return todayBookings;
    }

    public double getTodayRevenue() {
        return todayRevenue;
    }

    public int getMonthlyBookings() {
        return monthlyBookings;
    }

    public double getMonthlyRevenue() {
        return monthlyRevenue;
    }
}
