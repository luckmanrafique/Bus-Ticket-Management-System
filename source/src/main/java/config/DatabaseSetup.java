package config;

import util.SeatLayout;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the database and tables on first run, without touching existing data. */
public final class DatabaseSetup {
    private DatabaseSetup() {}

    public static void initialize() throws SQLException, IOException {
        try (Connection server = DriverManager.getConnection(
                DatabaseConnection.SERVER_URL, DatabaseConnection.USER, DatabaseConnection.PASSWORD);
             Statement st = server.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + DatabaseConnection.DATABASE + "`");
        }
        String script;
        try (InputStream in = DatabaseSetup.class.getResourceAsStream("/database/bus_ticket.sql")) {
            if (in == null) {
                throw new IOException("database/bus_ticket.sql is missing.");
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String sql : script.split(";")) {
                String trimmed = sql.strip();
                if (trimmed.startsWith("CREATE TABLE")) {
                    st.execute(trimmed);
                }
            }
            // Buses saved by the earlier version may have no seats.
            try (Statement query = con.createStatement();
                 ResultSet rs = query.executeQuery(
                         "SELECT bus_id, seat_capacity FROM buses b WHERE NOT EXISTS"
                                 + " (SELECT 1 FROM bus_seats s WHERE s.bus_id = b.bus_id)")) {
                while (rs.next()) {
                    SeatLayout.sync(con, rs.getInt(1), rs.getInt(2));
                }
            }
        }
    }

    public static boolean hasAdmin() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1")) {
            return rs.next();
        }
    }
}
