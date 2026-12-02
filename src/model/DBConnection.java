package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection
 * Manages JDBC connections to the MySQL database (dbecowarrior).
 * Configured for standard XAMPP defaults (host: localhost, user: root, empty password).
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/dbecowarrior?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] MySQL Connector/J driver not found in classpath!");
        }
    }

    private DBConnection() {}

    /**
     * Opens a new JDBC connection that is safe for try-with-resources and multi-threaded access.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void closeConnection() {
        // Connections are automatically closed via try-with-resources in PlayerDAO
    }
}
