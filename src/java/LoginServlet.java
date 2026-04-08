import jakarta.servlet.ServletException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet responsible for handling user login requests.
 * This servlet processes POST requests to authenticate users and creates a user session upon successful login.
 *
 * @author WangQingyu and LiJiaqi
 * @since 2024-11-09
 */
public class LoginServlet extends HttpServlet {
    private static final String AES_KEY = "1234567890123456"; // Placeholder AES key for encryption
    private static final String IV_STR = "1234567890123456"; // Placeholder IV string for encryption

    /**
     * Handles HTTP POST requests to login a user.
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

        resp.setContentType("text/plain");
        resp.setCharacterEncoding("UTF-8");

        try {
            String encryptedUsername = encryptUsername(username);
            String encryptedPassword = encryptPassword(password);
            if (authenticate(encryptedUsername, encryptedPassword, req)) {
                resp.getWriter().print("success");
            } else {
                resp.getWriter().print("Wrong account or password!");
            }
        } catch (Exception e) {
            resp.getWriter().print("Server error：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Authenticates the user against the database.
     *
     * @param encryptedUsername The encrypted username.
     * @param encryptedPassword The encrypted password.
     * @param req              The HttpServletRequest object.
     * @return true if authentication is successful, false otherwise.
     */
    private boolean authenticate(String encryptedUsername, String encryptedPassword, HttpServletRequest req) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            UserDAO userDAO = new UserDAO(conn);
            boolean authenticated = userDAO.authenticate(encryptedUsername, encryptedPassword);
            if (authenticated) {
                try (PreparedStatement pstmt = conn.prepareStatement("SELECT id, username, balance FROM users WHERE username = ?")) {
                    pstmt.setString(1, encryptedUsername);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            HttpSession session = req.getSession();
                            session.setAttribute("userID", rs.getString("id"));
                            session.setAttribute("username", rs.getString("username"));
                            session.setAttribute("balance", rs.getString("balance"));
                        }
                    }
                }
            }
            return authenticated;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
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
     * Handles HTTP GET requests by redirecting to the index page.
     *
     * @param req  The HttpServletRequest object.
     * @param resp The HttpServletResponse object.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect("index.html");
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
        return "LoginServlet - handles user login.";
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        System.out.println("LoginServlet destroyed...");
    }
}