import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing borrowed books.
 * This class encapsulates the database operations related to retrieving borrowed book records.
 *
 * @author WangQingyu and YuanHeyan
 * @since  2024-11-09
 */
public class BorrowedBooksDAO {
    private Connection connection; // Database connection object

    /**
     * Constructs a new BorrowedBooksDAO with the given database connection.
     *
     * @param connection The database connection to be used for operations.
     */
    public BorrowedBooksDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a list of borrowed book records for a given user ID.
     *
     * @param userId The ID of the user.
     * @return A list of borrowed book records.
     * @throws SQLException If a database access error occurs.
     */
    public List<BookBorrowRecord> getBorrowedBooksByUserId(String userId) throws SQLException {
        // SQL query to retrieve borrowed books with book details
        String sql = "SELECT b.BookID, b.Title, bb.borrow_date, bb.return_date " +
                      "FROM borrowed_books bb " +
                      "JOIN books b ON bb.book_id = b.BookID " +
                      "WHERE bb.user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Set the user ID parameter in the SQL query
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                // List to store borrowed book records
                List<BookBorrowRecord> borrowRecords = new ArrayList<>();
                while (rs.next()) {
                    // Create a new BookBorrowRecord and add it to the list
                    borrowRecords.add(new BookBorrowRecord(
                        rs.getString("BookID"),
                        rs.getString("Title"),
                        rs.getString("borrow_date"),
                        rs.getString("return_date") != null ? rs.getString("return_date") : "Not Returned"
                    ));
                }
                return borrowRecords; // Return the list of borrowed book records
            }
        }
    }
}