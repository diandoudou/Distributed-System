import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet responsible for deleting all returned book records for a user.
 * This servlet processes POST requests to delete the records and provides a JSON response.
 *
 * @author WangQingyu and LiWenshan
 * @since  2024-11-09
 */
public class DeleteAllReturnedBooksServlet extends HttpServlet {

    /**
     * Initializes the servlet.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If a servlet error occurs during initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        System.out.println("DeleteAllReturnedBooksServlet initialized...");
    }

    /**
     * Handles HTTP POST requests to delete all returned book records for a user.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userID = req.getParameter("userID");

        // Check if the user ID is provided
        if (userID == null || userID.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "User ID is required.");
            return;
        }

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Get the database connection
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            BookDAO bookDAO = new BookDAO(conn);

            // Delete the returned books records
            int rowsAffected = bookDAO.deleteReturnedBooksByUserId(userID);

            // Check if the deletion was successful
            if (rowsAffected > 0) {
                conn.commit();
                resp.getWriter().print("{\"message\": \"All returned books records deleted successfully.\"}");
                resp.sendRedirect("profileAndBorrowed.html?refresh=true");
            } else {
                conn.rollback();
                resp.getWriter().print("{\"error\": \"No returned books records found for deletion.\"}");
                resp.sendRedirect("error.html");
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().print("{\"error\": \"An error occurred. Please try again later.\"}");
            resp.sendRedirect("error.html");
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
        return "DeleteAllReturnedBooksServlet - handles deletion of all returned books records for a user.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("DeleteAllReturnedBooksServlet destroyed...");
    }
}