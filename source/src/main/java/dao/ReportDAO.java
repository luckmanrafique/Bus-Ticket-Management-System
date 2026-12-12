
package dao;

import config.DatabaseConnection;
import model.ReportSummary;
import java.util.LinkedHashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportDAO {

    public ReportSummary getReportSummary() {

        String sql = """
                SELECT
                    COUNT(*) AS total_bookings,

                    SUM(
                        CASE
                            WHEN booking_status = 'CONFIRMED'
                            THEN 1 ELSE 0
                        END
                    ) AS confirmed_bookings,

                    SUM(
                        CASE
                            WHEN booking_status = 'CANCELLED'
                            THEN 1 ELSE 0
                        END
                    ) AS cancelled_bookings,

                    COALESCE(SUM(
                        CASE
                            WHEN booking_status = 'CONFIRMED'
                            THEN total_amount ELSE 0
                        END
                    ), 0) AS total_revenue,

                    SUM(
                        CASE
                            WHEN DATE(booking_time) = CURDATE()
                            THEN 1 ELSE 0
                        END
                    ) AS today_bookings,

                    COALESCE(SUM(
                        CASE
                            WHEN DATE(booking_time) = CURDATE()
                                 AND booking_status = 'CONFIRMED'
                            THEN total_amount ELSE 0
                        END
                    ), 0) AS today_revenue,

                    SUM(
                        CASE
                            WHEN YEAR(booking_time) = YEAR(CURDATE())
                             AND MONTH(booking_time) = MONTH(CURDATE())
                            THEN 1 ELSE 0
                        END
                    ) AS monthly_bookings,

                    COALESCE(SUM(
                        CASE
                            WHEN YEAR(booking_time) = YEAR(CURDATE())
                             AND MONTH(booking_time) = MONTH(CURDATE())
                             AND booking_status = 'CONFIRMED'
                            THEN total_amount ELSE 0
                        END
                    ), 0) AS monthly_revenue

                FROM bookings
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new ReportSummary(
                        rs.getInt("total_bookings"),
                        rs.getInt("confirmed_bookings"),
                        rs.getInt("cancelled_bookings"),
                        rs.getDouble("total_revenue"),
                        rs.getInt("today_bookings"),
                        rs.getDouble("today_revenue"),
                        rs.getInt("monthly_bookings"),
                        rs.getDouble("monthly_revenue")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new ReportSummary(0, 0, 0, 0, 0, 0, 0, 0);
    }

    public Map<String, Double> getMonthlyRevenue() {

        Map<String, Double> monthlyRevenue = new LinkedHashMap<>();

        String sql = """
            SELECT
                DATE_FORMAT(booking_time, '%b %Y') AS month_name,
                SUM(total_amount) AS revenue
            FROM bookings
            WHERE booking_status = 'CONFIRMED'
            AND booking_time >= DATE_FORMAT(
                DATE_SUB(CURDATE(), INTERVAL 11 MONTH),
                '%Y-%m-01'
            )
            GROUP BY YEAR(booking_time), MONTH(booking_time)
            ORDER BY YEAR(booking_time), MONTH(booking_time)
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                monthlyRevenue.put(
                        rs.getString("month_name"),
                        rs.getDouble("revenue")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return monthlyRevenue;
    }

}
