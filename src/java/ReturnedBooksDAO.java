import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing returned book records.
 * This class encapsulates the database operations related to retrieving records of books that have been returned by users.
 *
 * @author WangQingyu and YuanHeyan
 * @since  2024-11-09
 */
public class ReturnedBooksDAO {
    private Connection connection; // Database connection object

    /**
     * Constructs a new ReturnedBooksDAO with the given database connection.
     *
     * @param connection The database connection to be used for operations.
     */
    public ReturnedBooksDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a list of returned book records for a given user ID.
     *
     * @param userId The ID of the user.
     * @return A list of returned book records.
     * @throws SQLException If a database access error occurs.
     */
    public List<BookReturnRecord> getReturnedBooksByUserId(String userId) throws SQLException {
        // SQL query to retrieve returned books with book details
        String sql = "SELECT rb.return_id, b.Title, rb.borrow_date, rb.return_date " +
                      "FROM returned_books rb " +
                      "JOIN books b ON rb.book_id = b.BookID " +
                      "WHERE rb.user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Set the user ID parameter in the SQL query
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                // List to store returned book records
                List<BookReturnRecord> returnRecords = new ArrayList<>();
                while (rs.next()) {
                    // Create a new BookReturnRecord and add it to the list
                    returnRecords.add(new BookReturnRecord(
                        rs.getString("return_id"),
                        rs.getString("Title"),
                        rs.getString("borrow_date"),
                        rs.getString("return_date")
                    ));
                }
                return returnRecords; // Return the list of returned book records
            }
        }
    }
}