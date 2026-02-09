package car_rental_book_and_manage.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class for managing database connections.
 */
public class DatabaseConnection {
    private static Connection connection;
    private static final String DB_PATH = "src/main/resources/database/Data.accdb";
    
    // Static block to load UCanAccess JDBC driver
    static {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("UCanAccess JDBC Driver not found: " + e.getMessage());
            e.printStackTrace();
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
            
            // Always get a fresh connection
            connection = DriverManager.getConnection(url);
            System.out.println("Connection to Access database successful!");
            return connection;
        } catch (SQLException e) {
            System.err.println("Error connecting to the database: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database", e);
        }
    }
}
