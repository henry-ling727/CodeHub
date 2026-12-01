import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.mindrot.jbcrypt.BCrypt;

public class Register {
    public static boolean registerStudent(
            String username, String email, String password,
            String firstName, String lastName, String studentNumber,
            String course, int yearLevel) {

        String userSql = """
            INSERT INTO users (username, email, password_hash, role)
            VALUES (?, ?, ?, 'student')
            """;
        String studentSql = """
            INSERT INTO students
            (user_id, first_name, last_name, student_number, course, year_level)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = con.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, email);
                    ps.setString(3, BCrypt.hashpw(password, BCrypt.gensalt()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not create user ID.");
                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(studentSql)) {
                    ps.setInt(1, userId);
                    ps.setString(2, firstName);
                    ps.setString(3, lastName);
                    ps.setString(4, studentNumber);
                    ps.setString(5, course);
                    ps.setInt(6, yearLevel);
                    ps.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                System.out.println("Registration failed: " + ex.getMessage());
                return false;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
            return false;
        }
    }
}
