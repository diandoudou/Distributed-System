import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet responsible for handling user logout requests.
 * This servlet invalidates the current user session, effectively logging the user out.
 *
 * @author WangQingyu and LiJiaqi
 * @since 2024-11-09
 */
@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    /**
     * Handles HTTP POST requests to logout a user.
     * This method invalidates the current session, clearing all session attributes and logging the user out.
     *
     * @param request  The HttpServletRequest object.
     * @param response The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Get the current session associated with the user
        HttpSession session = request.getSession();
        
        // Invalidate the session to log the user out
        session.invalidate();
        
        // Set the response content type to text/plain
        response.setContentType("text/plain");
        
        // Send a success response back to the client
        response.getWriter().write("success");
    }
}