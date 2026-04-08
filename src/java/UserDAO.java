import java.math.BigDecimal;
import java.sql.*;

/**
 * Data Access Object (DAO) for managing user-related database operations.
 * This class encapsulates the database interactions for user authentication, profile retrieval, and book return processing.
 *
 * @author WangQingyu and LiJiaqi
 * @since  2024-11-09
 */
public class UserDAO {
    private Connection connection;
    static final String AES_KEY = "1234567890123456"; // Placeholder AES key for encryption and decryption
    static final String IV_STR = "1234567890123456"; // Placeholder IV string for encryption and decryption

    /**
     * Constructs a new UserDAO with the given database connection.
     *
     * @param connection The database connection to be used for operations.
     */
    public UserDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param userId The ID of the user to retrieve.
     * @return The User object if found, or null if not found.
     * @throws SQLException If a database access error occurs.
     */
    public User getUserById(String userId) throws SQLException {
        String sql = "SELECT id, username, balance FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    byte[] encryptedUsernameBytes = rs.getBytes("username"); // Retrieve encrypted username (byte data)
                    String decryptedUsername = decryptUsername(encryptedUsernameBytes); // Decrypt username
                    return new User(rs.getString("id"), decryptedUsername, rs.getBigDecimal("balance"));
                }
            }
        }
        return null;
    }

    /**
     * Decrypts the username from byte array to string using AES decryption.
     *
     * @param encryptedUsernameBytes The encrypted username in byte array form.
     * @return The decrypted username string.
     */
    private String decryptUsername(byte[] encryptedUsernameBytes) {
        EncryptorAES encryptor = new EncryptorAES();

        try {
            String decryptedBytes = encryptor.decryptMessage(encryptedUsernameBytes, AES_KEY, IV_STR);
            return new String(decryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Authenticates a user by comparing the encrypted username and password hash.
     *
     * @param encryptedUsername The encrypted username.
     * @param encryptedPassword The encrypted password hash.
     * @return true if authentication is successful, false otherwise.
     */
    public boolean authenticate(String encryptedUsername, String encryptedPassword) {
        String sql = "SELECT id, username, balance, password_hash FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, encryptedUsername);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedPasswordHash = rs.getString("password_hash");
                    return storedPasswordHash.equals(encryptedPassword);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Checks if a username already exists in the database.
     *
     * @param encryptedUsername The encrypted username to check.
     * @return true if the username exists, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean checkUsernameExists(String encryptedUsername) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, encryptedUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserts a new user into the database.
     *
     * @param encryptedUsername The encrypted username.
     * @param encryptedPassword The encrypted password hash.
     * @return The number of rows affected (should be 1 for a successful insert).
     * @throws SQLException If a database access error occurs.
     */
    public int insertUser(String encryptedUsername, String encryptedPassword) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, encryptedUsername);
            stmt.setString(2, encryptedPassword);
            return stmt.executeUpdate();
        }
    }

    /**
     * Processes the return of a book by a user.
     *
     * @param bookID The ID of the book to return.
     * @param userID The ID of the user returning the book.
     * @return true if the book return was processed successfully, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean returnBook(String bookID, String userID) throws SQLException {
        String selectBorrowDateSql = "SELECT borrow_date FROM borrowed_books WHERE book_id = ? AND user_id = ?";
        try (PreparedStatement pstmtSelect = connection.prepareStatement(selectBorrowDateSql)) {
            pstmtSelect.setString(1, bookID);
            pstmtSelect.setString(2, userID);
            try (ResultSet rs = pstmtSelect.executeQuery()) {
                if (rs.next()) {
                    String borrowDate = rs.getString("borrow_date");

                    String insertReturnedSql = "INSERT INTO returned_books (user_id, book_id, borrow_date, return_date) VALUES (?, ?, ?, CURDATE())";
                    try (PreparedStatement pstmtInsert = connection.prepareStatement(insertReturnedSql)) {
                        pstmtInsert.setString(1, userID);
                        pstmtInsert.setString(2, bookID);
                        pstmtInsert.setString(3, borrowDate);
                        int insertCount = pstmtInsert.executeUpdate();

                        String deleteSql = "DELETE FROM borrowed_books WHERE book_id = ? AND user_id = ?";
                        try (PreparedStatement pstmtDelete = connection.prepareStatement(deleteSql)) {
                            pstmtDelete.setString(1, bookID);
                            pstmtDelete.setString(2, userID);
                            int deleteCount = pstmtDelete.executeUpdate();

                            String updateSql = "UPDATE books SET isBorrowed = 0 WHERE BookID = ?";
                            try (PreparedStatement pstmtUpdate = connection.prepareStatement(updateSql)) {
                                pstmtUpdate.setString(1, bookID);
                                int updateCount = pstmtUpdate.executeUpdate();

                                return insertCount > 0 && deleteCount > 0 && updateCount > 0;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    
       public boolean verifyOldPassword(String userId, String encryptedOldPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedPasswordHash = rs.getString("password_hash");
                    return storedPasswordHash.equals(encryptedOldPassword);
                }
            }
        }
        return false;
    }
    
    
      public void updatePassword(String userId, String encryptedNewPassword) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, encryptedNewPassword);
            stmt.setString(2, userId);
            stmt.executeUpdate();
        }
    }
      
      public void updateBalance(String userId, BigDecimal newBalance) throws SQLException {
    String sql = "UPDATE users SET balance = ? WHERE id = ?";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setBigDecimal(1, newBalance);
        stmt.setString(2, userId);
        stmt.executeUpdate();
    }
}
      
      
}