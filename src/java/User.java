import java.math.BigDecimal;

/**
 * Represents a user entity with its associated properties.
 * This class encapsulates the details of a user, such as their unique identifier, username, and balance.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class User {
    private String id;      // Unique identifier for the user
    private String username; // Username chosen by the user
    private BigDecimal balance; // User's balance in the system

    /**
     * Constructs a new User with the specified ID, username, and balance.
     *
     * @param id       the unique ID of the user
     * @param username the username of the user
     * @param balance  the initial balance of the user
     */
    public User(String id, String username, BigDecimal balance) {
        this.id = id;
        this.username = username;
        this.balance = balance;
    }

    /**
     * Gets the unique identifier of the user.
     *
     * @return the user's ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the username of the user.
     *
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the balance of the user.
     *
     * @return the user's balance
     */
    public BigDecimal getBalance() {
        return balance;
    }
     public void setBalance(BigDecimal balance) {
         this.balance = balance;
     }
}