import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet responsible for handling book borrowing requests.
 * This servlet processes POST requests to borrow a book, updating the book status,
 * user balance, and inserting a borrow record into the database.
 *
 * @author WangQingyu and ZhanDian
 * @since  2024-11-09
 */
public class BorrowBookServlet extends HttpServlet {

    /**
     * Initializes the servlet.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If a servlet error occurs during initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        System.out.println("BorrowBookServlet initialized...");
    }

    /**
     * Handles HTTP POST requests to borrow a book.
     * This method checks if the user has sufficient balance, updates the book status,
     * deducts the borrow price from the user's balance, and logs the borrow transaction.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String bookID = req.getParameter("bookID");
        String userBalance = req.getParameter("userBalance");
        String bookBorrowPrice = req.getParameter("bookBorrowPrice");
        String userID = req.getParameter("userID");

        if ("yes".equals(req.getParameter("confirm"))) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                BookDAO bookDAO = new BookDAO(conn);

                double balance = Double.parseDouble(userBalance);
                double borrowPrice = Double.parseDouble(bookBorrowPrice);
                
                
                 // Check if the book has already been purchased or borrowed
                if (bookDAO.isBookPurchased(bookID) || bookDAO.isBookBorrowed(bookID)) {
                    resp.getWriter().print("{\"error\": \"This book has already been purchased or borrowed.\"}");
                    conn.close();
                    return;
                }

                // Check if user balance is sufficient for the borrow price
                if (balance < borrowPrice) {
                    resp.setContentType("application/json");
                    resp.setCharacterEncoding("UTF-8");
                    resp.getWriter().print("{\"error\": \"Insufficient balance. Please top up your account.\"}");
                    return;
                }

                // Update book status, user balance, and insert borrow record
                if (!bookDAO.updateBookStatus(bookID) ||
                    !bookDAO.updateUserBalance(userID, borrowPrice) ||
                    !bookDAO.insertBorrowRecord(userID, bookID)) {
                    conn.rollback();
                    resp.setContentType("application/json");
                    resp.setCharacterEncoding("UTF-8");
                    resp.getWriter().print("{\"error\": \"Failed to process the borrow request.\"}");
                } else {
                    conn.commit();
                    resp.setContentType("application/json");
                    resp.setCharacterEncoding("UTF-8");
                    resp.getWriter().print("{\"message\": \"Book borrowed successfully.\"}");                                       
                }
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                resp.getWriter().print("{\"error\": \"An error occurred. Please try again later.\"}");
            }
        } else {
            resp.sendRedirect("home.html");
        }
    }

    /**
     * Handles HTTP GET requests by delegating to doPost method.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    /**
     * Returns the servlet configuration object.
     *
     * @return The servlet configuration.
     */
    @Override
    public ServletConfig getServletConfig() {
        return super.getServletConfig();
    }

    /**
     * Returns information about this servlet.
     *
     * @return A string describing the servlet.
     */
    @Override
    public String getServletInfo() {
        return "BorrowBookServlet - handles book borrowing.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("BorrowBookServlet destroyed...");
    }
}