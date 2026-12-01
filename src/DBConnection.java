import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/codeHubDB";
    private static final String USER = "root";

    // Replace this with your own local MySQL password.
    private static final String PASSWORD = "PUT_YOUR_MYSQL_PASSWORD_HERE";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
