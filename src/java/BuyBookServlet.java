import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet responsible for handling book buying requests.
 * This servlet processes POST requests to buy a book, updating the book status,
 * user balance, and inserting a buy record into the database.
 *
 * @author WangQingyu and ZhanDian
 * @since  2024-11-09
 */
public class BuyBookServlet extends HttpServlet {

    /**
     * Initializes the servlet.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If a servlet error occurs during initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        System.out.println("BuyBookServlet initialized...");
    }

    /**
     * Handles HTTP POST requests to buy a book.
     * This method checks if the user has sufficient balance, updates the book status,
     * deducts the book price from the user's balance, and logs the buy transaction.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String bookID = req.getParameter("bookID");
        String confirm = req.getParameter("confirm");
        String userBalance = req.getParameter("userBalance");
        String bookPrice = req.getParameter("bookPrice");
        String userID = req.getParameter("userID");
        String shippingAddress = req.getParameter("shippingAddress");
        String phoneNumber = req.getParameter("phoneNumber");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        if ("yes".equals(confirm)) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);
                BookDAO bookDAO = new BookDAO(conn);

                double balance = Double.parseDouble(userBalance);
                double price = Double.parseDouble(bookPrice);
                
                // Check if the book has already been purchased or borrowed
                if (bookDAO.isBookPurchased(bookID) || bookDAO.isBookBorrowed(bookID)) {
                    resp.getWriter().print("{\"error\": \"This book has already been purchased or borrowed.\"}");
                    conn.close();
                    return;
                }
                

                // Check if user balance is sufficient for the book price
                if (balance < price) {
                    resp.getWriter().print("{\"error\": \"Insufficient balance. Please top up your account.\"}");
                    return;
                }

                // Update book status, user balance, and insert buy record
                if (!bookDAO.updateBookPurchaseStatus(bookID) ||
                    !bookDAO.updateUserBalance(userID, price) ||
                    !bookDAO.insertBuyRecord(bookID, userID, shippingAddress, phoneNumber)) {
                    conn.rollback();
                    resp.getWriter().print("{\"error\": \"Failed to process the purchase.\"}");
                } else {
                    conn.commit();
                    resp.getWriter().print("{\"message\": \"Book bought successfully.\"}");
                }
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
                resp.getWriter().print("{\"error\": \"An error occurred. Please try again later.\"}");
            }
        } else {
            resp.getWriter().print("{\"error\": \"Purchase was not confirmed.\"}");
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
        return "BuyBookServlet - handles book buying.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("BuyBookServlet destroyed...");
    }
}