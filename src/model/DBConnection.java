package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection
 * Mengelola koneksi JDBC ke database MySQL (dbecowarrior).
 * Konfigurasi disesuaikan dengan standar XAMPP (host: localhost, user: root, pass: kosong).
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/dbecowarrior?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] Driver MySQL Connector/J tidak ditemukan di classpath!");
        }
    }

    private DBConnection() {}

    /**
     * Membuka koneksi JDBC baru yang aman dipakai bersama try-with-resources dan multi-thread.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void closeConnection() {
        // Koneksi ditutup otomatis oleh try-with-resources di PlayerDAO
    }
}
