package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton class that manages the PostgreSQL database connection.
 *
 * HOW TO CONFIGURE:
 *   1. Set DB_URL  — change "student_management" if your DB name differs.
 *   2. Set DB_USER — your PostgreSQL username (default is usually "postgres").
 *   3. Set DB_PASS — your PostgreSQL password.
 *
 * Usage anywhere in the app:
 *   Connection conn = DatabaseConnection.getConnection();
 */
public class DatabaseConnection {

    // ─── Database Configuration ───────────────────────────────────────────────
    // *** UPDATE THESE THREE VALUES BEFORE RUNNING THE APPLICATION ***

    private static final String DB_URL  = "jdbc:postgresql://localhost:5432/student_management";
    private static final String DB_USER = "postgres";   // <-- change this
    private static final String DB_PASS = "password";   // <-- change this

    // ─── Singleton instance ───────────────────────────────────────────────────

    private static Connection connection = null;

    /**
     * Private constructor — prevents direct instantiation.
     * Use getConnection() instead.
     */
    private DatabaseConnection() {}

    /**
     * Returns the singleton Connection object.
     * Creates a new connection if one does not exist or has been closed.
     *
     * @return active PostgreSQL Connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Explicitly load the PostgreSQL JDBC driver
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                System.out.println("[DB] Connection established successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("PostgreSQL JDBC Driver not found. "
                        + "Make sure the dependency is in pom.xml.", e);
            }
        }
        return connection;
    }

    /**
     * Closes the database connection.
     * Call this when the application is shutting down.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
