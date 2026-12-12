
package dao;

import config.DatabaseConnection;
import model.Seat;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    public List<Seat> getSeatsForTrip(int tripId) {

        List<Seat> seats = new ArrayList<>();

        String sql = """
                SELECT
                    s.seat_id,
                    s.bus_id,
                    s.seat_number,
                    CASE
                        WHEN b.booking_id IS NOT NULL THEN 1
                        ELSE 0
                    END AS is_booked
                FROM trips t
                JOIN bus_seats s ON s.bus_id = t.bus_id
                LEFT JOIN booking_seats bs
                    ON bs.trip_id = t.trip_id
                    AND bs.seat_number = s.seat_number
                LEFT JOIN bookings b
                    ON b.booking_id = bs.booking_id
                    AND b.booking_status = 'CONFIRMED'
                WHERE t.trip_id = ?
                ORDER BY s.seat_id
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tripId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Seat seat = new Seat(
                            rs.getInt("seat_id"),
                            rs.getInt("bus_id"),
                            rs.getString("seat_number"),
                            rs.getInt("is_booked") == 1
                    );

                    seats.add(seat);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return seats;
    }

    public boolean isSeatAvailable(int tripId, String seatNumber) {

        String sql = """
                SELECT COUNT(*)
                FROM booking_seats bs
                JOIN bookings b ON b.booking_id = bs.booking_id
                WHERE bs.trip_id = ?
                AND bs.seat_number = ?
                AND b.booking_status = 'CONFIRMED'
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tripId);
            ps.setString(2, seatNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
