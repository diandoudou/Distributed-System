import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * This class is responsible for managing database connections using HikariCP,
 * a high-performance JDBC connection pool.
 *
 * @author WangQingyu and LiWenshan
 * @since  2024-11-09
 */
public class DatabaseConnection {
    // The JDBC URL for connecting to the MySQL database
    private static final String URL = "jdbc:mysql://localhost:3306/BookStore?useUnicode=true&characterEncoding=UTF-8&zeroDateTimeBehavior=CONVERT_TO_NULL";
    // The username for the database connection  192.168.116.75
    static final String USER = "root";
    // The password for the database connection
    static final String PASSWORD = "wy134679";

    /**
     * Static code block that attempts to load the MySQL JDBC driver when the class is loaded.
     * This is necessary for older versions of Java that do not automatically load JDBC drivers.
     */
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            // Handle the exception, such as logging it or throwing a runtime exception
            throw new RuntimeException("MySQL JDBC driver not found.", e);
        }
    }

    /**
     * HikariCP configuration settings.
     */
    private static final HikariConfig config = new HikariConfig();
    static {
        // Set the JDBC URL, username, and password for the HikariCP configuration
        config.setJdbcUrl(URL);
        config.setUsername(USER);
        config.setPassword(PASSWORD);
        // Enable the prepared statement cache
        config.addDataSourceProperty("cachePrepStmts", "true");
        // Set the size of the prepared statement cache
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        // Set the maximum length of SQL that can be cached in the prepared statement cache
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
    }

    /**
     * The HikariCP data source that manages the pool of database connections.
     */
    private static final DataSource dataSource = new HikariDataSource(config);

    /**
     * Retrieves a database connection from the HikariCP connection pool.
     *
     * @return A Connection object representing the database connection.
     * @throws SQLException If a database access error occurs or the connection pool is not properly configured.
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}