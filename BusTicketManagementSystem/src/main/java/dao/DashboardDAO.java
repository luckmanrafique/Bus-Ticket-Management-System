
package dao;

import config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    private int getCount(String sql) {

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalBuses() {

        String sql = """
                SELECT COUNT(*)
                FROM buses
                """;

        return getCount(sql);
    }

    public int getTodaysTrips() {

        String sql = """
                SELECT COUNT(*)
                FROM trips
                WHERE departure_date = CURDATE()
                AND trip_status = 'SCHEDULED'
                """;

        return getCount(sql);
    }

    public int getTicketsSoldToday() {

        String sql = """
                SELECT COUNT(*)
                FROM bookings
                WHERE DATE(booking_time) = CURDATE()
                AND booking_status = 'CONFIRMED'
                """;

        return getCount(sql);
    }

    public int getCancelledTickets() {

        String sql = """
                SELECT COUNT(*)
                FROM bookings
                WHERE booking_status = 'CANCELLED'
                """;

        return getCount(sql);
    }

    public int getTodaysStaffBookings(int staffId) {

        String sql = """
            SELECT COUNT(*)
            FROM bookings
            WHERE booked_by = ?
            AND DATE(booking_time) = CURDATE()
            AND booking_status = 'CONFIRMED'
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, staffId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getAvailableTrips() {

        String sql = """
            SELECT COUNT(*)
            FROM trips
            WHERE departure_date >= CURDATE()
            AND trip_status = 'SCHEDULED'
            """;

        return getCount(sql);
    }

    public int getStaffCancellations(int staffId) {

        String sql = """
            SELECT COUNT(*)
            FROM ticket_cancellations
            WHERE cancelled_by = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, staffId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public double getTodaysStaffSales(int staffId) {

        String sql = """
            SELECT COALESCE(SUM(total_amount), 0)
            FROM bookings
            WHERE booked_by = ?
            AND DATE(booking_time) = CURDATE()
            AND booking_status = 'CONFIRMED'
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, staffId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

}
