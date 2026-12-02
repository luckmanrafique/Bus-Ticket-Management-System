package dao;

import config.DatabaseConnection;
import model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    public List<Ticket> searchTicketsByPhone(String phone) {

        List<Ticket> tickets = new ArrayList<>();

        String sql = """
                SELECT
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
                    b.total_amount,
                    b.booking_status
                FROM bookings b
                JOIN trips t ON b.trip_id = t.trip_id
                JOIN buses bus ON t.bus_id = bus.bus_id
                JOIN routes r ON t.route_id = r.route_id
                WHERE b.phone = ?
                ORDER BY b.booking_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone.trim());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Ticket ticket = new Ticket(
                            rs.getString("ticket_number"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("bus_number"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("departure_date"),
                            rs.getString("departure_time"),
                            rs.getString("seat_numbers"),
                            rs.getDouble("total_amount"),
                            rs.getString("booking_status")
                    );

                    tickets.add(ticket);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }
}
