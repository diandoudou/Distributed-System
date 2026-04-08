import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Servlet responsible for handling requests to retrieve a list of books.
 * It interacts with the database to fetch books based on the provided nationality or search query,
 * and returns the list in JSON format.
 *
 * @author WangQingyu and ZhangDian
 * @since  2024-11-09
 */
public class BookListServlet extends HttpServlet {
    private BookDAO bookDAO; // Instance of BookDAO for database operations

    /**
     * Initializes the servlet and sets up the database connection.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If a servlet error occurs during initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        System.out.println("BookListServlet initialized...");
        // Establish a database connection and create an instance of BookDAO
        try {
            Connection connection = DatabaseConnection.getConnection();
            bookDAO = new BookDAO(connection);
        } catch (SQLException e) {
            throw new ServletException("Database connection failed", e);
        }
    }

    /**
     * Handles HTTP GET requests to retrieve the list of books.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        
        String nationality = req.getParameter("nationality");
        String search = req.getParameter("search");
        List<Book> books;
        
        try {
            if (search != null && !search.isEmpty()) {
                books = bookDAO.getBooksBySearch(search);
            } else {
                books = bookDAO.getBooks(nationality);
            }
        } catch (SQLException e) {
            throw new ServletException("Database access error", e);
        }
        
        // Convert the list of books to JSON format
        out.println("[");
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
            String publishDateStr = (book.getPublishDate() != null) ? dateFormat.format(book.getPublishDate()) : "null";
            String descriptionStr = (book.getDescription() != null) ? book.getDescription() : "null";
            out.println(String.format("{"
                + "\"id\": \"" + book.getId() + "\","
                + "\"title\": \"" + book.getTitle() + "\","
                + "\"author\": \"" + book.getAuthor() + "\","
                + "\"description\": \"" + descriptionStr + "\"," 
                + "\"price\": " + book.getPrice() + ","
                + "\"publishDate\": \"" + publishDateStr + "\","
                + "\"borrowPrice\": " + book.getBorrowPrice() + ","
                + "\"imageFilename\": \"" + book.getImageFilename() + "\""
                
                + "}",
                book.getId(), 
                book.getTitle(), 
                book.getAuthor(),
                 descriptionStr,
                book.getPrice(),
                publishDateStr,
                book.getBorrowPrice(),
                book.getImageFilename()
                
            ));
            if (i < books.size() - 1) {
                out.println(",");
            }
        }
        out.println("]");
        out.close();
    }

    /**
     * Destroys the servlet and closes the database connection.
     */
    @Override
    public void destroy() {
        System.out.println("BookListServlet destroyed...");
        if (bookDAO != null) {
            try {
                bookDAO.closeConnection();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}