import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing purchased book records.
 * This class encapsulates the database operations related to retrieving records of books purchased by users.
 *
 * @author WangQingyu and ZhanDian
 * @since  2024-11-09
 */
public class PurchasedBooksDAO {
    private Connection connection; // Database connection object

    /**
     * Constructs a new PurchasedBooksDAO with the given database connection.
     *
     * @param connection The database connection to be used for operations.
     */
    public PurchasedBooksDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a list of purchased book records for a given user ID.
     *
     * @param userId The ID of the user.
     * @return A list of purchased book records.
     * @throws SQLException If a database access error occurs.
     */
    public List<BookPurchaseRecord> getPurchasedBooksByUserId(String userId) throws SQLException {
        // SQL query to retrieve purchased books with book details
        String sql = "SELECT p.purchase_id, p.book_id, b.Title, p.purchase_date, p.shipping_address, p.phone_number " +
                      "FROM book_purchases p " +
                      "JOIN books b ON p.book_id = b.BookID " +
                      "WHERE p.user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Set the user ID parameter in the SQL query
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                // List to store purchased book records
                List<BookPurchaseRecord> purchaseRecords = new ArrayList<>();
                while (rs.next()) {
                    // Create a new BookPurchaseRecord and add it to the list
                    purchaseRecords.add(new BookPurchaseRecord(
                        rs.getString("purchase_id"),
                        rs.getString("book_id"),
                        rs.getString("Title"),
                        rs.getString("purchase_date"),
                        rs.getString("shipping_address"),
                        rs.getString("phone_number")
                    ));
                }
                return purchaseRecords; // Return the list of purchased book records
            }
        }
    }
}