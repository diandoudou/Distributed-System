import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

/**
 * Servlet responsible for handling user registration requests.
 * This servlet processes POST requests to register new users and provides HTML JavaScript alerts for success or error messages.
 *
 * @author WangQingyu and LiJiaqi
 * @since  2024-11-09
 */
public class RegisterServlet extends HttpServlet {
    private static final String AES_KEY = "1234567890123456"; // Placeholder AES key for encryption
    private static final String IV_STR = "1234567890123456"; // Placeholder IV string for encryption

    /**
     * Handles HTTP POST requests to register a new user.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            try {
                String encryptedUsername = encryptUsername(username);
                String encryptedPassword = encryptPassword(password);

                Connection conn = null;
                try {
                    conn = DatabaseConnection.getConnection();
                    conn.setAutoCommit(false); // Start transaction
                    UserDAO userDAO = new UserDAO(conn);

                    if (userDAO.checkUsernameExists(encryptedUsername)) {
                        out.println("<script>alert('Username already exists');</script>");
                        conn.rollback(); // Rollback transaction
                        return;
                    }

                    int rows = userDAO.insertUser(encryptedUsername, encryptedPassword);
                    conn.commit(); // Commit transaction
                    if (rows > 0) {
                        out.println("<script>alert('Registration successful'); " +
                                   "document.location='index.html';</script>");
                    } else {
                        out.println("<script>alert('Registration failed');</script>");
                    }
                } catch (Exception e) {
                    out.println("<script>alert('Database error: " + e.getMessage() + "');</script>");
                    e.printStackTrace();
                    if (conn != null) {
                        try {
                            conn.rollback(); // Rollback transaction
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                } finally {
                    if (conn != null) {
                        try {
                            conn.close();
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Encrypts the password using AES encryption.
     *
     * @param password The password to encrypt.
     * @return The encrypted password or null if encryption fails.
     */
    private String encryptPassword(String password) {
        EncryptorAES encryptor = new EncryptorAES();
        try {
            return new String(encryptor.encyptMessage(password, AES_KEY, IV_STR));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Encrypts the username using AES encryption.
     *
     * @param username The username to encrypt.
     * @return The encrypted username or null if encryption fails.
     */
    private String encryptUsername(String username) {
        EncryptorAES encryptor = new EncryptorAES();
        try {
            return new String(encryptor.encyptMessage(username, AES_KEY, IV_STR));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Handles HTTP GET requests by redirecting to the registration page.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect("register.html");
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
        return "RegisterServlet - handles user registration.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("RegisterServlet destroyed...");
    }
}