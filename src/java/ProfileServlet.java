import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

/**
 * Servlet responsible for handling requests to retrieve user profile information.
 * This servlet provides a JSON response containing the user's ID, username, and balance.
 *
 * @author WangQingyu and LiWenshan
 * @since 2024-11-09
 */
public class ProfileServlet extends HttpServlet {

    /**
     * Handles HTTP GET requests to retrieve user profile information.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check if the user is authenticated by looking for an existing session and userID attribute
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userID") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().print("{\"error\": \"Unauthorized\"");
            return;
        }

        // Retrieve the user ID from the session
        String userID = (String) session.getAttribute("userID");
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Create a UserDAO instance to interact with the database
            UserDAO userDAO = new UserDAO(conn);
            // Retrieve the user object from the database using the user ID
            User user = userDAO.getUserById(userID);
            if (user != null) {
                PrintWriter out = resp.getWriter();
                // Write the user profile information in JSON format
                out.print("{");
                out.print("\"id\": \"" + user.getId() + "\",");
                out.print("\"username\": \"" + user.getUsername() + "\",");
                out.print("\"balance\": \"" + user.getBalance() + "\"");
                out.print("}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().print("{\"error\": \"Database error\"");
        }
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
        return "ProfileServlet - handles user profile information.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("ProfileServlet destroyed...");
    }
}