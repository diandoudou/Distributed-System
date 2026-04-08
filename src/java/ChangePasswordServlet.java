import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;

/**
 * Servlet that handles password change requests
 *
 * @author WangQingyu and LiJiaqi
 * @since  2024-11-09
 */
@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {
    // AES key used for password encryption
    private static final String AES_KEY = "1234567890123456";
    // IV string used for password encryption
    private static final String IV_STR = "1234567890123456";

    /**
     * Handles the HTTP POST request for changing user password.
     *
     * @param request  the HttpServletRequest object that contains the request the client has made of the servlet
     * @param response the HttpServletResponse object that contains the response the servlet sends to the client
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an input or output error occurs while the servlet is handling the HTTP request
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Retrieve the session or return 401 if not authenticated
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userID") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"error\": \"Unauthorized\"}");
            return;
        }

        // Retrieve user ID, old password, and new password from the session and request parameters
        String userID = (String) session.getAttribute("userID");
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");

        try {
            // Encrypt old and new passwords using AES encryption
            String encryptedOldPassword = encryptPassword(oldPassword, AES_KEY, IV_STR);
            String encryptedNewPassword = encryptPassword(newPassword, AES_KEY, IV_STR);

            // Obtain a database connection and attempt to update the password
            try (Connection conn = DatabaseConnection.getConnection()) {
                UserDAO userDAO = new UserDAO(conn);
                // Verify the old password and update if correct
                if (userDAO.verifyOldPassword(userID, encryptedOldPassword)) { // Using the new verifyOldPassword method
                    userDAO.updatePassword(userID, encryptedNewPassword);
                    // Redirect to the login page after a refresh delay
                    response.setHeader("Refresh", "5;url=index.html");
                    response.getWriter().print("{\"message\": \"Password updated successfully. You will be redirected to the login page in 2 seconds.\"}");
                } else {
                    // Return an error message if the old password is incorrect
                    response.getWriter().print("{\"error\": \"Old password is incorrect\"}");
                }
            }
        } catch (Exception e) {
            // Log the exception and return a database error message
            e.printStackTrace();
            response.getWriter().print("{\"error\": \"Database error\"}");
        }
    }

    /**
     * Encrypts a password using AES encryption.
     *
     * @param password the password to encrypt
     * @param aesKey   the AES key for encryption
     * @param ivStr    the IV string for encryption
     * @return the encrypted password or null if an error occurs
     */
    private String encryptPassword(String password, String aesKey, String ivStr) {
        EncryptorAES encryptor = new EncryptorAES();
        try {
            // Encrypt the password and return the encrypted string
            return new String(encryptor.encyptMessage(password, aesKey, ivStr));
        } catch (Exception e) {
            // Log the exception and return null if an error occurs
            e.printStackTrace();
            return null;
        }
    }
}