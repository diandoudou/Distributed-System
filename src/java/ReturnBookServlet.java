import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;

/**
 * Servlet responsible for handling book return requests.
 * This servlet processes POST requests to update the book status to returned and handles the user session.
 *
 * @author WangQingyu and YuanHeyan
 * @since  2024-11-09
 */
public class ReturnBookServlet extends HttpServlet {

    /**
     * Initializes the servlet.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If a servlet error occurs during initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        System.out.println("ReturnBookServlet initialized...");
    }

    /**
     * Handles HTTP POST requests to return a book.
     * This method checks for confirmation, retrieves the book ID and user ID, and processes the book return.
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

        if ("yes".equals(confirm)) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                UserDAO userDAO = new UserDAO(conn);
                HttpSession session = req.getSession();
                String userID = session.getAttribute("userID").toString();

                // Start transaction
                conn.setAutoCommit(false);

                // Process the book return and check for success
                boolean success = userDAO.returnBook(bookID, userID);
                conn.commit();

                if (success) {
                    resp.sendRedirect("profileAndBorrowed.html");
                } else {
                    conn.rollback();
                    resp.sendRedirect("error.html");
                }
            } catch (Exception e) {
                e.printStackTrace();
                resp.sendRedirect("error.html");
            }
        } else {
            resp.sendRedirect("profileAndBorrowed.html");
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
        return "ReturnBookServlet - handles book returning.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("ReturnBookServlet destroyed...");
    }
}