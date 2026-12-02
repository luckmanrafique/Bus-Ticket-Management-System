package dao;
import model.Cancellation;
import java.util.ArrayList;
import java.util.List;
import config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CancellationDAO {

    public boolean cancelTicket(
            int bookingId,
            int cancelledBy,
            String cancellationReason
    ) {

        String bookingSql = """
                SELECT booking_status
                FROM bookings
                WHERE booking_id = ?
                FOR UPDATE
                """;

        String seatsSql = """
                SELECT GROUP_CONCAT(
                    seat_number
                    ORDER BY seat_number
                    SEPARATOR ', '
                ) AS seat_numbers
                FROM booking_seats
                WHERE booking_id = ?
                """;

        String cancellationSql = """
                INSERT INTO ticket_cancellations
                (booking_id, cancelled_by, seat_numbers, cancellation_reason)
                VALUES (?, ?, ?, ?)
                """;

        String deleteSeatsSql = """
                DELETE FROM booking_seats
                WHERE booking_id = ?
                """;

        String updateBookingSql = """
                UPDATE bookings
                SET booking_status = 'CANCELLED'
                WHERE booking_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String bookingStatus;

                try (PreparedStatement ps =
                             con.prepareStatement(bookingSql)) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Booking not found.");
                        }

                        bookingStatus = rs.getString("booking_status");
                    }
                }

                if (!"CONFIRMED".equals(bookingStatus)) {
                    throw new SQLException(
                            "This ticket is already cancelled or unavailable."
                    );
                }

                String seatNumbers;

                try (PreparedStatement ps =
                             con.prepareStatement(seatsSql)) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            seatNumbers = rs.getString("seat_numbers");
                        } else {
                            seatNumbers = null;
                        }
                    }
                }

                if (seatNumbers == null || seatNumbers.isBlank()) {
                    throw new SQLException(
                            "No booked seats found for this ticket."
                    );
                }

                try (PreparedStatement ps =
                             con.prepareStatement(cancellationSql)) {

                    ps.setInt(1, bookingId);
                    ps.setInt(2, cancelledBy);
                    ps.setString(3, seatNumbers);
                    ps.setString(4, cancellationReason);

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(deleteSeatsSql)) {

                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(updateBookingSql)) {

                    ps.setInt(1, bookingId);

                    int updated = ps.executeUpdate();

                    if (updated != 1) {
                        throw new SQLException(
                                "Unable to update booking status."
                        );
                    }
                }

                con.commit();

                return true;

            } catch (SQLException e) {

                con.rollback();
                e.printStackTrace();

                return false;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }
    public List<Cancellation> getAllCancellations() {

        List<Cancellation> cancellations = new ArrayList<>();

        String sql = """
            SELECT
                c.cancellation_id,
                c.booking_id,
                b.ticket_number,
                b.customer_name,
                b.phone,
                c.seat_numbers,
                c.cancellation_reason,
                u.full_name AS cancelled_by,
                c.cancelled_at
            FROM ticket_cancellations c
            JOIN bookings b ON c.booking_id = b.booking_id
            JOIN users u ON c.cancelled_by = u.user_id
            ORDER BY c.cancellation_id DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cancellation cancellation = new Cancellation(
                        rs.getInt("cancellation_id"),
                        rs.getInt("booking_id"),
                        rs.getString("ticket_number"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getString("seat_numbers"),
                        rs.getString("cancellation_reason"),
                        rs.getString("cancelled_by"),
                        rs.getString("cancelled_at")
                );

                cancellations.add(cancellation);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cancellations;
    }
    public List<Cancellation> getStaffCancellations(
            int staffId,
            String phone
    ) {

        List<Cancellation> cancellations = new ArrayList<>();

        String sql = """
            SELECT
                c.cancellation_id,
                c.booking_id,
                b.ticket_number,
                b.customer_name,
                b.phone,
                c.seat_numbers,
                c.cancellation_reason,
                u.full_name AS cancelled_by,
                c.cancelled_at
            FROM ticket_cancellations c
            JOIN bookings b ON c.booking_id = b.booking_id
            JOIN users u ON c.cancelled_by = u.user_id
            WHERE c.cancelled_by = ?
            AND b.phone LIKE ?
            ORDER BY c.cancellation_id DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, staffId);
            ps.setString(2, "%" + (phone == null ? "" : phone.trim()) + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cancellation cancellation = new Cancellation(
                            rs.getInt("cancellation_id"),
                            rs.getInt("booking_id"),
                            rs.getString("ticket_number"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("seat_numbers"),
                            rs.getString("cancellation_reason"),
                            rs.getString("cancelled_by"),
                            rs.getString("cancelled_at")
                    );

                    cancellations.add(cancellation);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cancellations;
    }
}
