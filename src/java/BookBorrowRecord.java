/**
 * Represents a record of a book borrowing transaction.
 * This class encapsulates the details of a book that has been borrowed, including
 * the book's ID, title, the date it was borrowed, and the date it was returned.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class BookBorrowRecord {
    // Unique identifier for the book
    private String bookID;
    // Title of the book
    private String title;
    // Date when the book was borrowed
    private String borrowDate;
    // Date when the book was returned
    private String returnDate;

    /**
     * Constructs a new BookBorrowRecord with the specified details.
     *
     * @param bookID      the unique ID of the book
     * @param title       the title of the book
     * @param borrowDate  the date the book was borrowed
     * @param returnDate  the date the book was returned
     */
    public BookBorrowRecord(String bookID, String title, String borrowDate, String returnDate) {
        this.bookID = bookID;
        this.title = title;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    /**
     * Gets the unique identifier of the book.
     *
     * @return the book's ID
     */
    public String getBookID() {
        return bookID;
    }

    /**
     * Gets the title of the book.
     *
     * @return the book's title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the date when the book was borrowed.
     *
     * @return the borrow date
     */
    public String getBorrowDate() {
        return borrowDate;
    }

    /**
     * Gets the date when the book was returned.
     *
     * @return the return date
     */
    public String getReturnDate() {
        return returnDate;
    }
}