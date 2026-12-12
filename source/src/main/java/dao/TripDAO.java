
package dao;

import config.DatabaseConnection;
import model.Trip;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TripDAO {

    public boolean addTrip(int busId, int routeId,
                           String journeyDate, String departureTime) {

        String sql = "INSERT INTO trips " +
                "(bus_id, route_id, departure_date, departure_time) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, busId);
            ps.setInt(2, routeId);
            ps.setDate(3, Date.valueOf(journeyDate));
            ps.setTime(4, Time.valueOf(
                    java.time.LocalTime.parse(departureTime)
            ));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Trip> getAllTrips() {

        List<Trip> trips = new ArrayList<>();

        String sql = """
                SELECT t.trip_id, t.bus_id, t.route_id,
                       b.bus_number,
                       r.source, r.destination,
                       t.departure_date, t.departure_time,
                       t.trip_status
                FROM trips t
                JOIN buses b ON t.bus_id = b.bus_id
                JOIN routes r ON t.route_id = r.route_id
                ORDER BY t.trip_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                trips.add(new Trip(
                        rs.getInt("trip_id"),
                        rs.getInt("bus_id"),
                        rs.getInt("route_id"),
                        rs.getString("bus_number"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getDate("departure_date").toString(),
                        rs.getTime("departure_time").toString(),
                        rs.getString("trip_status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return trips;
    }

    public boolean updateTripStatus(int tripId, String status) {

        String sql = "UPDATE trips SET trip_status = ? WHERE trip_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, tripId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTrip(int tripId) {

        String sql = "DELETE FROM trips WHERE trip_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tripId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
