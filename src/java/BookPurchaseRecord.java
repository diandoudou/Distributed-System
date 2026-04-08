/**
 * Represents a record of a book purchase transaction.
 * This class encapsulates the details of a book purchase, including the purchase ID,
 * book ID, title, purchase date, shipping address, and phone number.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class BookPurchaseRecord {
    // Unique identifier for the purchase record
    private String purchaseId;
    // Identifier for the book that was purchased
    private String bookId;
    // Title of the book that was purchased
    private String title;
    // Date when the book was purchased
    private String purchaseDate;
    // Shipping address for the purchased book
    private String shippingAddress;
    // Phone number associated with the purchase
    private String phoneNumber;

    /**
     * Constructs a new BookPurchaseRecord with the specified details.
     *
     * @param purchaseId       the unique ID of the purchase record
     * @param bookId          the ID of the book that was purchased
     * @param title           the title of the book that was purchased
     * @param purchaseDate    the date the book was purchased
     * @param shippingAddress the shipping address for the purchased book
     * @param phoneNumber     the phone number associated with the purchase
     */
    public BookPurchaseRecord(String purchaseId, String bookId, String title, String purchaseDate, String shippingAddress, String phoneNumber) {
        this.purchaseId = purchaseId;
        this.bookId = bookId;
        this.title = title;
        this.purchaseDate = purchaseDate;
        this.shippingAddress = shippingAddress;
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets the unique identifier of the purchase record.
     *
     * @return the purchase ID
     */
    public String getPurchaseId() {
        return purchaseId;
    }

    /**
     * Gets the identifier of the book that was purchased.
     *
     * @return the book ID
     */
    public String getBookId() {
        return bookId;
    }

    /**
     * Gets the title of the book that was purchased.
     *
     * @return the book title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the date when the book was purchased.
     *
     * @return the purchase date
     */
    public String getPurchaseDate() {
        return purchaseDate;
    }

    /**
     * Gets the shipping address for the purchased book.
     *
     * @return the shipping address
     */
    public String getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Gets the phone number associated with the purchase.
     *
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
}