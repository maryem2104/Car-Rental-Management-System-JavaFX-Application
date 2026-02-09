package car_rental_book_and_manage.Objects;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Represents an administrator in the system.
 */
public class Admin {
    private int id;
    private String username;
    private String hashedPassword;

    /**
     * Default constructor.
     */
    public Admin() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id           The admin ID
     * @param username     The admin username
     * @param hashedPassword The hashed password
     */
    public Admin(int id, String username, String hashedPassword) {
        this.id = id;
        this.username = username;
        this.hashedPassword = hashedPassword;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    /**
     * Checks if the provided password matches the stored hashed password.
     *
     * @param plainPassword The plain text password to check
     * @return true if the password matches, false otherwise
     */
    public boolean checkPassword(String plainPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

    /**
     * Hashes a plain text password.
     *
     * @param plainPassword The plain text password to hash
     * @return The hashed password
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }
}
