package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection - Manages MySQL database connection
 * IMPORTANT: Change DB_USER and DB_PASS to match your MySQL settings
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3307/Tableterk";
    private static final String DB_USER  = "root";      // <-- Change this if needed
    private static final String DB_PASS  = "lion";          // <-- Change this to your MySQL password

    private static Connection connection = null;

    // Private constructor - no one should instantiate this class
    private DBConnection() {}

    /**
     * Returns a single shared Connection (Singleton pattern)
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
                System.out.println("✅ Database connected successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ JDBC Driver not found! Make sure mysql-connector.jar is in /lib");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed! Check your MySQL credentials.");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Closes the connection (call on app shutdown)
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
