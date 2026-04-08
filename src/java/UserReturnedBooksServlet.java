import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.List;

/**
 * Servlet responsible for handling requests to retrieve a list of books returned by a user.
 * This servlet provides a JSON response containing the list of returned books.
 *
 * @author WangQingyu and YuanHeyan
 * @since  2024-11-09
 */
@WebServlet("/UserReturnedBooksServlet")
public class UserReturnedBooksServlet extends HttpServlet {

    /**
     * Handles HTTP GET requests to retrieve a list of books returned by a user.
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
            // Create a ReturnedBooksDAO instance to interact with the database
            ReturnedBooksDAO returnedBooksDAO = new ReturnedBooksDAO(conn);
            // Retrieve the list of returned book records for the user
            List<BookReturnRecord> returnRecords = returnedBooksDAO.getReturnedBooksByUserId(userID);
            PrintWriter out = resp.getWriter();
            // Start the JSON array
            out.print("[");
            boolean first = true;
            for (BookReturnRecord record : returnRecords) {
                // Add a comma between JSON objects in the array, except for the first one
                if (!first) {
                    out.print(",");
                } else {
                    first = false;
                }
                // Write the JSON object for the current record
                out.print("{");
                out.print("\"ReturnID\": \"" + record.getReturnId() + "\",");
                out.print("\"Title\": \"" + record.getTitle() + "\",");
                out.print("\"BorrowDate\": \"" + record.getBorrowDate() + "\",");
                out.print("\"ReturnDate\": \"" + record.getReturnDate() + "\"");
                out.print("}");
            }
            // End the JSON array
            out.print("]");
        } catch (Exception e) {
            e.printStackTrace();
            resp.getWriter().print("{\"error\": \"Database error\"}");
        }
    }
}