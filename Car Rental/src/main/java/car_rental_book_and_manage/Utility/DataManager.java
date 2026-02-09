package car_rental_book_and_manage.Utility;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

/**
 * Utility class for managing database connections.
 */
public class DataManager {

    private static final String DB_PATH = "src/main/resources/database/Data.accdb";
    
    // Static block to load UCanAccess JDBC driver
    static {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
            System.out.println("UCanAccess JDBC Driver loaded successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("UCanAccess JDBC Driver not found: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionInInitializerError("UCanAccess JDBC Driver not found");
        }
    }
    
    /**
     * Gets a connection to the database.
     * 
     * @return The database connection
     */
    public static Connection getConnection() {
        try {
            // UCanAccess connection string
            String url = "jdbc:ucanaccess://" + DB_PATH + ";ignoreCase=true";
            
            // Debug log to track connection creation
            System.out.println("Creating database connection to: " + url);
            
            // Always get a fresh connection
            Connection connection = DriverManager.getConnection(url);
            System.out.println("Connection to Access database successful!");
            return connection;
        } catch (SQLException e) {
            System.err.println("Error connecting to the database: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database", e);
        }
    }
    
    /**
     * Closes the given connection.
     *
     * @param connection The connection to close
     */
    public static void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully");
            }
        } catch (SQLException e) {
            System.err.println("Error in closing connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * For compatibility with older code
     */
    public static void disconnect(Connection connection) {
        closeConnection(connection);
    }
}