
package dao;
import model.Booking;
import java.util.ArrayList;
import config.DatabaseConnection;

import java.sql.*;
import java.util.List;

public class BookingDAO {

    public boolean createBooking(
            int tripId,
            String customerName,
            String phone,
            List<String> seats,
            int bookedBy,
            String paymentMethod
    ) {

        if (seats == null || seats.isEmpty()) {
            return false;
        }

        String fareSQL = """
                SELECT r.fare
                FROM trips t
                JOIN routes r ON t.route_id = r.route_id
                WHERE t.trip_id = ?
                AND t.trip_status = 'SCHEDULED'
                AND t.departure_date >= CURDATE()
                """;

        String bookingSQL = """
                INSERT INTO bookings
                (ticket_number, trip_id, customer_name, phone,
                 seat_count, total_amount, booking_status, booked_by)
                VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMED', ?)
                """;

        String seatCheckSQL = """
                SELECT COUNT(*)
                FROM booking_seats
                WHERE trip_id = ?
                AND seat_number = ?
                """;

        String seatInsertSQL = """
                INSERT INTO booking_seats
                (booking_id, trip_id, seat_number)
                VALUES (?, ?, ?)
                """;

        String paymentSQL = """
                INSERT INTO payments
                (booking_id, amount, payment_method, payment_status)
                VALUES (?, ?, ?, 'PAID')
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double fare;

                try (PreparedStatement ps = con.prepareStatement(fareSQL)) {
                    ps.setInt(1, tripId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Trip is not available.");
                        }

                        fare = rs.getDouble("fare");
                    }
                }

                for (String seat : seats) {
                    try (PreparedStatement ps =
                                 con.prepareStatement(seatCheckSQL)) {

                        ps.setInt(1, tripId);
                        ps.setString(2, seat);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();

                            if (rs.getInt(1) > 0) {
                                throw new SQLException(
                                        "Seat " + seat + " is already booked."
                                );
                            }
                        }
                    }
                }

                double totalAmount = fare * seats.size();

                String ticketNumber = "TKT-" +
                        System.currentTimeMillis();

                int bookingId;

                try (PreparedStatement ps = con.prepareStatement(
                        bookingSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, ticketNumber);
                    ps.setInt(2, tripId);
                    ps.setString(3, customerName);
                    ps.setString(4, phone);
                    ps.setInt(5, seats.size());
                    ps.setDouble(6, totalAmount);
                    ps.setInt(7, bookedBy);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Unable to create booking."
                            );
                        }

                        bookingId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(seatInsertSQL)) {

                    for (String seat : seats) {
                        ps.setInt(1, bookingId);
                        ps.setInt(2, tripId);
                        ps.setString(3, seat);
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(paymentSQL)) {

                    ps.setInt(1, bookingId);
                    ps.setDouble(2, totalAmount);
                    ps.setString(3, paymentMethod);

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getLatestTicketNumber(int bookedBy) {

        String sql = """
            SELECT ticket_number
            FROM bookings
            WHERE booked_by = ?
            ORDER BY booking_id DESC
            LIMIT 1
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookedBy);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("ticket_number");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Booking> getAllBookings(String phone, String status) {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
            SELECT
                b.booking_id,
                b.ticket_number,
                b.customer_name,
                b.phone,
                bus.bus_number,
                r.source,
                r.destination,
                t.departure_date,
                t.departure_time,
                (
                    SELECT GROUP_CONCAT(
                        bs.seat_number
                        ORDER BY bs.seat_number
                        SEPARATOR ', '
                    )
                    FROM booking_seats bs
                    WHERE bs.booking_id = b.booking_id
                ) AS seat_numbers,
                b.seat_count,
                b.total_amount,
                b.booking_status,
                u.full_name AS booked_by,
                b.booking_time
            FROM bookings b
            JOIN trips t ON b.trip_id = t.trip_id
            JOIN buses bus ON t.bus_id = bus.bus_id
            JOIN routes r ON t.route_id = r.route_id
            JOIN users u ON b.booked_by = u.user_id
            WHERE b.phone LIKE ?
            AND b.booking_status LIKE ?
            ORDER BY b.booking_id DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String phoneFilter = phone == null ? "" : phone.trim();
            String statusFilter = status == null || status.equals("ALL")
                    ? "%"
                    : status;

            ps.setString(1, "%" + phoneFilter + "%");
            ps.setString(2, statusFilter);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Booking booking = new Booking(
                            rs.getInt("booking_id"),
                            rs.getString("ticket_number"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("bus_number"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("departure_date"),
                            rs.getString("departure_time"),
                            rs.getString("seat_numbers"),
                            rs.getInt("seat_count"),
                            rs.getDouble("total_amount"),
                            rs.getString("booking_status"),
                            rs.getString("booked_by"),
                            rs.getString("booking_time")
                    );

                    bookings.add(booking);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    public List<Booking> getStaffBookings(
            int staffId,
            String phone,
            String status
    ) {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
            SELECT
                b.booking_id,
                b.ticket_number,
                b.customer_name,
                b.phone,
                bus.bus_number,
                r.source,
                r.destination,
                t.departure_date,
                t.departure_time,
                (
                    SELECT GROUP_CONCAT(
                        bs.seat_number
                        ORDER BY bs.seat_number
                        SEPARATOR ', '
                    )
                    FROM booking_seats bs
                    WHERE bs.booking_id = b.booking_id
                ) AS seat_numbers,
                b.seat_count,
                b.total_amount,
                b.booking_status,
                u.full_name AS booked_by,
                b.booking_time
            FROM bookings b
            JOIN trips t ON b.trip_id = t.trip_id
            JOIN buses bus ON t.bus_id = bus.bus_id
            JOIN routes r ON t.route_id = r.route_id
            JOIN users u ON b.booked_by = u.user_id
            WHERE b.booked_by = ?
            AND b.phone LIKE ?
            AND b.booking_status LIKE ?
            ORDER BY b.booking_id DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String phoneFilter = phone == null ? "" : phone.trim();

            String statusFilter =
                    status == null || status.equals("ALL")
                            ? "%"
                            : status;

            ps.setInt(1, staffId);
            ps.setString(2, "%" + phoneFilter + "%");
            ps.setString(3, statusFilter);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Booking booking = new Booking(
                            rs.getInt("booking_id"),
                            rs.getString("ticket_number"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("bus_number"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("departure_date"),
                            rs.getString("departure_time"),
                            rs.getString("seat_numbers"),
                            rs.getInt("seat_count"),
                            rs.getDouble("total_amount"),
                            rs.getString("booking_status"),
                            rs.getString("booked_by"),
                            rs.getString("booking_time")
                    );

                    bookings.add(booking);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

}
