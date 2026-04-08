import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;

/**
 * A utility class for performing backups of a MySQL database.
 * 
 * @author WangQingyu and LiWenshan
 * @since 2024-11-09
 */
public class MySQLBackupUtil {

    /**
     * Database connection details and backup settings.
     */
    private static final String host = "localhost"; // The hostname or IP of the MySQL server
    private static final String port = "3306"; // The port number of the MySQL server
    private static final String user = "root"; // The username for the MySQL account
    private static final String password = "wy134679"; // The password for the MySQL account
    private static final String database = "bookstore"; // The name of the database to backup
    private static final String backupDir = "E:/MySql/"; // The directory where backups will be stored
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"); // Formatter for the backup file name

    /**
     * Performs the backup of the specified MySQL database.
     */
    public static void performBackup() {
        // Get all files in the backup directory and sort them by last modified date
        File dir = new File(backupDir);
        File[] files = dir.listFiles((d, name) -> name.startsWith("backup_") && name.endsWith(".sql"));
        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        }

        // If there are more than 5 backup files, delete the oldest one(s)
        while (files != null && files.length > 5) {
            files[0].delete();
            files = Arrays.copyOfRange(files, 1, files.length);
        }

        // Create a new backup file name with the current timestamp
        String backupFileName = "backup_" + LocalDateTime.now().format(formatter) + ".sql";

        // Construct the mysqldump command for backup
        String command = String.format("mysqldump -h %s -P %s -u %s -p%s %s > %s%s",
                host, port, user, password, database, backupDir, backupFileName);

        // Execute the backup command
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"cmd.exe", "/C", command});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            // Read and print the output of the backup command
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            // Wait for the backup process to finish and check the exit code
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Backup successful, file saved at: " + backupDir + backupFileName);
            } else {
                System.out.println("Backup failed, error code: " + exitCode);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}