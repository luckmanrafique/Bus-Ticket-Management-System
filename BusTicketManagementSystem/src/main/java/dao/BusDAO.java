
package dao;

import config.DatabaseConnection;
import model.Bus;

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
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bus.getBusName());
            ps.setString(2, bus.getBusNumber());
            ps.setString(3, bus.getBusType());
            ps.setInt(4, bus.getSeatCapacity());
            ps.setString(5, bus.getStatus());

            return ps.executeUpdate() > 0;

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

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Bus update failed!");
            e.printStackTrace();
            return false;
        }
    }

    // Delete a bus
    public boolean deleteBus(int busId) {

        String sql = "DELETE FROM buses WHERE bus_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, busId);

            return ps.executeUpdate() > 0;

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
