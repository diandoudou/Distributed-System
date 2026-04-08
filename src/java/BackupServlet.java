import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Timer;
import java.util.TimerTask;

/**
 * This servlet is responsible for initiating and managing database backups.
 * It uses a timer to schedule backups at regular intervals and provides a simple
 * HTTP endpoint to trigger a backup manually.
 *
 * @author WangQingyu and LiWenshan
 * @since  2024-11-09
 */
public class BackupServlet extends HttpServlet implements Servlet {

    private Timer timer; // Timer for scheduling backup tasks

    /**
     * Initializes the servlet and sets up the timer for automatic backups.
     *
     * @param servletConfig The configuration for this servlet.
     * @throws ServletException If an error occurs during servlet initialization.
     */
    @Override
    public void init(ServletConfig servletConfig) throws ServletException {
        super.init(servletConfig);
        System.out.println("BackupServlet initialized...");
        initTimer();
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
     * Handles HTTP requests to this servlet.
     *
     * @param sr  The servlet request.
     * @param sr1 The servlet response.
     * @throws ServletException If a servlet error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    public void service(ServletRequest sr, ServletResponse sr1) throws ServletException, IOException {
        HttpServletRequest request = (HttpServletRequest) sr;
        HttpServletResponse response = (HttpServletResponse) sr1;

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            MySQLBackupUtil.performBackup(); // Perform the backup operation
            out.println("Database backup operation has started. Please check the server logs for details.");
        } catch (Exception e) {
            out.println("Error occurred during backup: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    /**
     * Initializes the timer to schedule regular backups.
     */
    private void initTimer() {
        timer = new Timer();
        // Schedule the backup task to run every 10 seconds with no initial delay
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                MySQLBackupUtil.performBackup();
            }
        }, 0, 10000);
    }

    /**
     * Returns information about this servlet.
     *
     * @return A string describing the servlet.
     */
    @Override
    public String getServletInfo() {
        return "BackupServlet - A servlet used to backup a MySQL database";
    }

    /**
     * Destroys the servlet and stops the timer.
     */
    @Override
    public void destroy() {
        System.out.println("BackupServlet destroyed...");
        if (timer != null) {
            timer.cancel(); // Cancel the timer to stop scheduled tasks
        }
    }

    /**
     * This method is required by the Servlet interface but not used in this implementation.
     *
     * @throws ServletException If a servlet error occurs.
     */
    @Override
    public void init() throws ServletException {
        // Not used in this implementation
    }

    /**
     * This method is required by the Servlet interface but not used in this implementation.
     *
     * @return null
     */
    public ServletConfig getConfig() {
        // Not used in this implementation
        return null;
    }
}