package car_rental_book_and_manage.Utility;

import car_rental_book_and_manage.Objects.Admin;
import car_rental_book_and_manage.Objects.AdminDB;

/**
 * Utility class for creating admin accounts programmatically.
 * This is a temporary solution until UI-based admin creation is implemented.
 */
public class AdminCreator {
    
    /**
     * Creates a new admin account with the provided username and password.
     * 
     * @param username The admin username
     * @param password The admin password (will be hashed)
     * @return true if admin creation was successful, false otherwise
     */
    public static boolean createAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.isEmpty()) {
            System.err.println("Username and password cannot be empty");
            return false;
        }
        
        AdminDB adminDB = new AdminDB();
        
        Admin newAdmin = new Admin();
        newAdmin.setUsername(username.trim());
        newAdmin.setHashedPassword(Admin.hashPassword(password));
        
        boolean success = adminDB.insertAdmin(newAdmin);
        
        if (success) {
            System.out.println("Admin account created successfully: " + username);
        } else {
            System.err.println("Failed to create admin account. Username may already exist.");
        }
        
        return success;
    }
    
    /**
     * Creates a default admin account.
     * 
     * @return true if admin creation was successful, false otherwise
     */
    public static boolean createDefaultAdmin() {
        return createAdmin("admin", "admin123");
    }
    
    /**
     * Creates multiple admin accounts from a list.
     * 
     * @param usernames The list of usernames
     * @param passwords The list of passwords (must be same length as usernames)
     * @return The number of successfully created accounts
     */
    public static int createMultipleAdmins(String[] usernames, String[] passwords) {
        if (usernames == null || passwords == null || usernames.length != passwords.length) {
            System.err.println("Username and password arrays must be non-null and of equal length");
            return 0;
        }
        
        int successCount = 0;
        for (int i = 0; i < usernames.length; i++) {
            if (createAdmin(usernames[i], passwords[i])) {
                successCount++;
            }
        }
        
        return successCount;
    }
}
