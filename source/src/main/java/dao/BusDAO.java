
package dao;

import config.DatabaseConnection;
import model.Bus;
import util.SeatLayout;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {

    // Add a new bus
    public boolean addBus(Bus bus) {

        String sql = """
                INSERT INTO buses
                (bus_name, bus_number, bus_type, seat_capacity, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            con.setAutoCommit(false);

            ps.setString(1, bus.getBusName());
            ps.setString(2, bus.getBusNumber());
            ps.setString(3, bus.getBusType());
            ps.setInt(4, bus.getSeatCapacity());
            ps.setString(5, bus.getStatus());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    return false;
                }
                SeatLayout.sync(con, keys.getInt(1), bus.getSeatCapacity());
            }
            con.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Bus insertion failed!");
            e.printStackTrace();
            return false;
        }
    }

    // Get all buses
    public List<Bus> getAllBuses() {

        List<Bus> buses = new ArrayList<>();

        String sql = "SELECT * FROM buses ORDER BY bus_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                buses.add(new Bus(
                        rs.getInt("bus_id"),
                        rs.getString("bus_name"),
                        rs.getString("bus_number"),
                        rs.getString("bus_type"),
                        rs.getInt("seat_capacity"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve buses!");
            e.printStackTrace();
        }

        return buses;
    }

    // Update bus information
    public boolean updateBus(Bus bus) {

        String sql = """
                UPDATE buses
                SET bus_name = ?, bus_number = ?,
                    bus_type = ?, seat_capacity = ?
                WHERE bus_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bus.getBusName());
            ps.setString(2, bus.getBusNumber());
            ps.setString(3, bus.getBusType());
            ps.setInt(4, bus.getSeatCapacity());
            ps.setInt(5, bus.getBusId());

            boolean updated = ps.executeUpdate() > 0;
            if (updated) {
                SeatLayout.sync(con, bus.getBusId(), bus.getSeatCapacity());
            }
            return updated;

        } catch (SQLException e) {
            System.out.println("Bus update failed!");
            e.printStackTrace();
            return false;
        }
    }

    // Delete a bus and its seats (fails if the bus has trips)
    public boolean deleteBus(int busId) {

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement seats = con.prepareStatement("DELETE FROM bus_seats WHERE bus_id = ?");
             PreparedStatement bus = con.prepareStatement("DELETE FROM buses WHERE bus_id = ?")) {

            con.setAutoCommit(false);
            try {
                seats.setInt(1, busId);
                seats.executeUpdate();
                bus.setInt(1, busId);
                boolean deleted = bus.executeUpdate() > 0;
                con.commit();
                return deleted;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Bus deletion failed!");
            e.printStackTrace();
            return false;
        }
    }

    // Search buses
    public List<Bus> searchBuses(String keyword) {

        List<Bus> buses = new ArrayList<>();

        String sql = """
                SELECT * FROM buses
                WHERE bus_name LIKE ?
                OR bus_number LIKE ?
                OR bus_type LIKE ?
                ORDER BY bus_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    buses.add(new Bus(
                            rs.getInt("bus_id"),
                            rs.getString("bus_name"),
                            rs.getString("bus_number"),
                            rs.getString("bus_type"),
                            rs.getInt("seat_capacity"),
                            rs.getString("status")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Bus search failed!");
            e.printStackTrace();
        }

        return buses;
    }

    // Change bus status
    public boolean updateBusStatus(int busId, String status) {

        String sql = """
                UPDATE buses
                SET status = ?
                WHERE bus_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, busId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Bus status update failed!");
            e.printStackTrace();
            return false;
        }
    }
}
