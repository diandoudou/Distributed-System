import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class represents a Data Access Object (DAO) for managing book-related operations in the database.
 * It encapsulates the logic for retrieving, updating, and manipulating book data.
 *
 * @author WangQingyu and ZhangDian
 * @since  2024-11-09
 */
public class BookDAO {
    private Connection connection;

    /**
     * Constructs a new BookDAO with the given database connection.
     *
     * @param connection The database connection to be used for operations.
     */
    public BookDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a list of books that are neither purchased nor borrowed, optionally filtered by nationality.
     *
     * @param nationality The nationality to filter books by, or null/empty for no filter.
     * @return A list of books matching the criteria.
     * @throws SQLException If a database access error occurs.
     */
    public List<Book> getBooks(String nationality) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE isPurchased = 0 AND isBorrowed = 0";
        if (nationality != null && !nationality.isEmpty()) {
            sql += " AND nationality = ?";
        }
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            if (nationality != null && !nationality.isEmpty()) {
                stmt.setString(1, nationality);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getString("BookID"));
                    book.setTitle(rs.getString("Title"));
                    book.setAuthor(rs.getString("Author")); // Assuming 'Author' is the correct field name
                    book.setPrice(rs.getDouble("Price"));
                    book.setPublishDate(rs.getDate("PublishDate"));
                    book.setBorrowPrice(rs.getDouble("BorrowPrice"));
                    book.setImageFilename(rs.getString("image_filename"));
                    book.setNationality(rs.getString("nationality"));
                    book.setDescription(rs.getString("description"));
                    books.add(book);
                }
            }
        }
        return books;
    }

    /**
     * Retrieves a list of books that match the given search query in the title.
     *
     * @param searchQuery The search query to filter books by.
     * @return A list of books matching the search query.
     * @throws SQLException If a database access error occurs.
     */
    public List<Book> getBooksBySearch(String searchQuery) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE isPurchased = 0 AND isBorrowed = 0 AND Title LIKE ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + searchQuery + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getString("BookID"));
                    book.setTitle(rs.getString("Title"));
                    book.setAuthor(rs.getString("Author")); // Assuming 'Author' is the correct field name
                    book.setPrice(rs.getDouble("Price"));
                    book.setPublishDate(rs.getDate("PublishDate"));
                    book.setBorrowPrice(rs.getDouble("BorrowPrice"));
                    book.setImageFilename(rs.getString("image_filename"));
                    book.setNationality(rs.getString("nationality"));
                    book.setDescription(rs.getString("description"));
                    books.add(book);
                }
            }
        }
        return books;
    }

    /**
     * Updates the status of a book to borrowed.
     *
     * @param bookId The ID of the book to update.
     * @return true if the book's status was updated, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean updateBookStatus(String bookId) throws SQLException {
        String sql = "UPDATE books SET isBorrowed = 1 WHERE BookID = ? AND isBorrowed = 0";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, bookId);
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        }
    }

    /**
     * Updates the status of a book to purchased.
     *
     * @param bookId The ID of the book to update.
     * @return true if the book's status was updated, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean updateBookPurchaseStatus(String bookId) throws SQLException {
        String sql = "UPDATE books SET isPurchased = 1 WHERE BookID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, bookId);
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        }
    }

    /**
     * Updates the user's balance after borrowing a book.
     *
     * @param userId The ID of the user.
     * @param borrowPrice The price to deduct from the user's balance.
     * @return true if the user's balance was updated, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean updateUserBalance(String userId, double borrowPrice) throws SQLException {
        String sql = "UPDATE users SET balance = balance - ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, borrowPrice);
            stmt.setString(2, userId);
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        }
    }

    /**
     * Inserts a new borrow record into the database.
     *
     * @param userId The ID of the user borrowing the book.
     * @param bookId The ID of the book being borrowed.
     * @return true if the record was inserted, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean insertBorrowRecord(String userId, String bookId) throws SQLException {
        String sql = "INSERT INTO borrowed_books (user_id, book_id, borrow_date) VALUES (?, ?, NOW())";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, bookId);
            int insertedRows = stmt.executeUpdate();
            return insertedRows > 0;
        }
    }

    /**
     * Inserts a new purchase record into the database.
     *
     * @param bookId The ID of the book being purchased.
     * @param userId The ID of the user making the purchase.
     * @param shippingAddress The shipping address for the purchase.
     * @param phoneNumber The phone number for the purchase.
     * @return true if the record was inserted, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean insertBuyRecord(String bookId, String userId, String shippingAddress, String phoneNumber) throws SQLException {
        String sql = "INSERT INTO book_purchases (book_id, user_id, purchase_date, shipping_address, phone_number) VALUES (?, ?, NOW(), ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, bookId);
            stmt.setString(2, userId);
            stmt.setString(3, shippingAddress);
            stmt.setString(4, phoneNumber);
            int insertedRows = stmt.executeUpdate();
            return insertedRows > 0;
        }
    }

    /**
     * Deletes all returned book records for a given user.
     *
     * @param userId The ID of the user.
     * @return The number of rows deleted.
     * @throws SQLException If a database access error occurs.
     */
    public int deleteReturnedBooksByUserId(String userId) throws SQLException {
        String sql = "DELETE FROM returned_books WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate();
        }
    }
    
     /**
     * Checks if a book has already been purchased.
     *
     * @param bookId The ID of the book to check.
     * @return true if the book has been purchased, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean isBookPurchased(String bookId) throws SQLException {
        String sql = "SELECT isPurchased FROM books WHERE BookID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("isPurchased") == 1;
                }
            }
        }
        return false;
    }
    
    /**
    * Checks if a book has already been borrowed.
    *
    * @param bookId The ID of the book to check.
    * @return true if the book has been borrowed, false otherwise.
    * @throws SQLException If a database access error occurs.
    */
    public boolean isBookBorrowed(String bookId) throws SQLException {
        String sql = "SELECT isBorrowed FROM books WHERE BookID = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("isBorrowed") == 1;
                }
                return false; // Return false if no record is found for the bookId
            }
        }
    }

    /**
     * Closes the database connection.
     *
     * @throws SQLException If a database access error occurs.
     */
    public void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}