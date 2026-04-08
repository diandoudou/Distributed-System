import java.util.Date;

/**
 * Represents a book entity with its associated properties.
 * This class encapsulates the details of a book, such as its identifier, title, author,
 * price, publication date, borrow price, image file name, and nationality.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
public class Book {
    // Unique identifier for the book
    private String id;
    // Title of the book
    private String title;
    // Author of the book
    private String author;
    // Price of the book
    private Double price;
    // Date when the book was published
    private Date publishDate;
    // Price to borrow the book
    private Double borrowPrice;
    // File name of the book's image
    private String imageFilename;
    // Nationality or origin of the book
    private String nationality;
    private String description;
    
    
    
    
    public String getDescription() {
       
        return this.description;
    }
    

   
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the unique identifier of the book.
     *
     * @return the book's ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the book.
     *
     * @param id the new ID for the book.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the title of the book.
     *
     * @return the book's title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the book.
     *
     * @param title the new title for the book.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the author of the book.
     *
     * @return the book's author.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Sets the author of the book.
     *
     * @param author the new author for the book.
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Gets the price of the book.
     *
     * @return the book's price.
     */
    public Double getPrice() {
        return price;
    }

    /**
     * Sets the price of the book.
     *
     * @param price the new price for the book.
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * Gets the publication date of the book.
     *
     * @return the book's publication date.
     */
    public Date getPublishDate() {
        return publishDate;
    }

    /**
     * Sets the publication date of the book.
     *
     * @param publishDate the new publication date for the book.
     */
    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    /**
     * Gets the borrow price of the book.
     *
     * @return the book's borrow price.
     */
    public Double getBorrowPrice() {
        return borrowPrice;
    }

    /**
     * Sets the borrow price of the book.
     *
     * @param borrowPrice the new borrow price for the book.
     */
    public void setBorrowPrice(Double borrowPrice) {
        this.borrowPrice = borrowPrice;
    }

    /**
     * Gets the file name of the book's image.
     *
     * @return the book's image file name.
     */
    public String getImageFilename() {
        return imageFilename;
    }

    /**
     * Sets the file name of the book's image.
     *
     * @param imageFilename the new image file name for the book.
     */
    public void setImageFilename(String imageFilename) {
        this.imageFilename = imageFilename;
    }

    /**
     * Gets the nationality or origin of the book.
     *
     * @return the book's nationality.
     */
    public String getNationality() {
        return nationality;
    }

    /**
     * Sets the nationality or origin of the book.
     *
     * @param nationality the new nationality for the book.
     */
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }
}