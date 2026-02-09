package car_rental_book_and_manage;

import car_rental_book_and_manage.Utility.AdminCreator;
import java.util.Scanner;

/**
 * Simple command-line tool to create admin accounts.
 * Run this class directly to create admin accounts.
 */
public class CreateAdmin {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("Car Rental Admin Account Creator");
        System.out.println("========================================");
        
        // Offer options
        while (true) {
            System.out.println("\nOptions:");
            System.out.println("1. Create default admin (admin/admin123)");
            System.out.println("2. Create custom admin account");
            System.out.println("3. Exit");
            System.out.print("\nEnter choice (1-3): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    boolean defaultSuccess = AdminCreator.createDefaultAdmin();
                    if (defaultSuccess) {
                        System.out.println("Default admin account created successfully!");
                    }
                    break;
                    
                case "2":
                    System.out.print("Enter admin username: ");
                    String username = scanner.nextLine().trim();
                    
                    System.out.print("Enter admin password: ");
                    String password = scanner.nextLine();
                    
                    boolean customSuccess = AdminCreator.createAdmin(username, password);
                    if (customSuccess) {
                        System.out.println("Custom admin account created successfully!");
                    }
                    break;
                    
                case "3":
                    System.out.println("Exiting admin creator. Goodbye!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                    break;
            }
        }
    }
}
