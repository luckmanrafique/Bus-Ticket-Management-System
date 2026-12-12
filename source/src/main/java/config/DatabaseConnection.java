package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Defaults suit XAMPP. Override them with a db.properties file next to the JAR. */
public class DatabaseConnection {
    private static final Properties SETTINGS = load();

    public static final String SERVER_URL = SETTINGS.getProperty("db.server", "jdbc:mysql://localhost:3306/");
    public static final String DATABASE = SETTINGS.getProperty("db.name", "bus_ticket_db");
    public static final String URL = SERVER_URL + DATABASE;
    public static final String USER = SETTINGS.getProperty("db.user", "root");
    public static final String PASSWORD = SETTINGS.getProperty("db.password", "");

    private static Properties load() {
        Properties properties = new Properties();
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
