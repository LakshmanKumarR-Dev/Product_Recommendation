package com.recommenda.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection — Singleton utility for JDBC connections.
 *
 * Configure your database URL, username and password below.
 * Supports MySQL (default), PostgreSQL, or any JDBC-compatible DB.
 */
public class DatabaseConnection {

    // ── Database Configuration ─────────────────────────────────────────
    // UPDATE THESE VALUES to match your environment:
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/recommenda_db";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "your_password";
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    // For PostgreSQL, use:
    //   jdbc:postgresql://localhost:5432/recommenda_db
    //   org.postgresql.Driver
    // ──────────────────────────────────────────────────────────────────

    private static Connection connection = null;

    /**
     * Returns a singleton JDBC connection.
     * Creates a new one if it's null or closed.
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(JDBC_DRIVER);
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("[Recommenda] Database connected: " + DB_URL);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC driver not found: " + JDBC_DRIVER, e);
        }
        return connection;
    }

    /**
     * Closes the connection (call on app shutdown).
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[Recommenda] Database connection closed.");
            } catch (SQLException e) {
                System.err.println("[Recommenda] Error closing connection: " + e.getMessage());
            }
        }
    }
}
