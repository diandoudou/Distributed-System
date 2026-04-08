/**
 * Represents a record of a book return transaction.
 * This class encapsulates the details of a book that has been returned, including
 * the return ID, title, borrow date, and return date.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class BookReturnRecord {
    // Unique identifier for the return record
    private String returnId;
    // Title of the book that was returned
    private String title;
    // Date when the book was borrowed
    private String borrowDate;
    // Date when the book was returned
    private String returnDate;

    /**
     * Constructs a new BookReturnRecord with the specified details.
     *
     * @param returnId     the unique ID of the return record
     * @param title       the title of the book that was returned
     * @param borrowDate  the date the book was borrowed
     * @param returnDate  the date the book was returned
     */
    public BookReturnRecord(String returnId, String title, String borrowDate, String returnDate) {
        this.returnId = returnId;
        this.title = title;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    /**
     * Gets the unique identifier of the return record.
     *
     * @return the return ID
     */
    public String getReturnId() {
        return returnId;
    }

    /**
     * Gets the title of the book that was returned.
     *
     * @return the book title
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