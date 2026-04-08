import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;

/**
 * Servlet responsible for handling user recharge requests.
 * This servlet processes POST requests to recharge a user's account balance.
 *
 * @author WangQingyu and SongWanlin
 * @since  2024-11-09
 */
@WebServlet("/RechargeServlet")
public class RechargeServlet extends HttpServlet {
    /**
     * Handles the HTTP POST request for user recharge.
     * @param request the HttpServletRequest object that contains the request the client has made of the servlet
     * @param response the HttpServletResponse object that contains the response the servlet sends to the client
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an input or output error occurs while the servlet is handling the HTTP request
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        // Check if the user is authenticated by looking for an existing session and userID attribute
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userID") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("<script>alert('Unauthorized'); window.location.href = 'index.html';</script>");
            return;
        }

        // Retrieve the user ID from the session
        String userID = (String) session.getAttribute("userID");
        String amountParam = request.getParameter("amount");
        BigDecimal amount = BigDecimal.ZERO;

        // Check if amountParam is empty or null, redirect to recharge.html
        if (amountParam == null || amountParam.trim().isEmpty()) {
            response.getWriter().print("<script>window.location.href = 'recharge.html';</script>");
            return;
        }

        // Determine the recharge amount, either from a preset amount or a custom amount
        if ("custom".equals(amountParam)) {
            amount = new BigDecimal(request.getParameter("customAmount"));
        } else {
            amount = new BigDecimal(amountParam);
        }

        // Process the recharge using the user ID and amount
        try (Connection conn = DatabaseConnection.getConnection()) {
            UserDAO userDAO = new UserDAO(conn);
            User user = userDAO.getUserById(userID);
            if (user != null) {
                // Update the user's balance and persist the changes to the database
                user.setBalance(user.getBalance().add(amount));
                userDAO.updateBalance(userID, user.getBalance());
                response.getWriter().print("<script>alert('Recharge successful'); window.location.href = 'profileAndBorrowed.html';</script>");
            } else {
                response.getWriter().print("<script>alert('User not found'); window.location.href = 'profileAndBorrowed.html';</script>");
            }
        } catch (Exception e) {
            // Handle any exceptions that occur during database operations
            e.printStackTrace();
            response.getWriter().print("<script>alert('Database error'); window.location.href = 'profileAndBorrowed.html';</script>");
        }
    }
}