package dao;

import config.DatabaseConnection;
import model.Route;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteDAO {

    public boolean addRoute(Route route) {

        String sql = """
                INSERT INTO routes
                (source, destination, distance, fare)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, route.getSource());
            ps.setString(2, route.getDestination());
            ps.setDouble(3, route.getDistance());
            ps.setDouble(4, route.getFare());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Route insertion failed!");
            e.printStackTrace();
            return false;
        }
    }

    public List<Route> getAllRoutes() {

        List<Route> routes = new ArrayList<>();

        String sql = "SELECT * FROM routes ORDER BY route_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                routes.add(new Route(
                        rs.getInt("route_id"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getDouble("distance"),
                        rs.getDouble("fare")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return routes;
    }

    public boolean updateRoute(Route route) {

        String sql = """
                UPDATE routes
                SET source = ?, destination = ?,
                    distance = ?, fare = ?
                WHERE route_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, route.getSource());
            ps.setString(2, route.getDestination());
            ps.setDouble(3, route.getDistance());
            ps.setDouble(4, route.getFare());
            ps.setInt(5, route.getRouteId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteRoute(int routeId) {

        String sql = "DELETE FROM routes WHERE route_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, routeId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Route deletion failed!");
            e.printStackTrace();
            return false;
        }
    }

    public List<Route> searchRoutes(String keyword) {

        List<Route> routes = new ArrayList<>();

        String sql = """
                SELECT * FROM routes
                WHERE source LIKE ?
                OR destination LIKE ?
                ORDER BY route_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    routes.add(new Route(
                            rs.getInt("route_id"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getDouble("distance"),
                            rs.getDouble("fare")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return routes;
    }
}
