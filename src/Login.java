import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

public class Login {

    public static void main(String[] args) {

        int studentId = loginUser(
            "testuser02",
            "TestPassword1234"
        );

        if (studentId != -1) {
            System.out.println("Login successful!");
            System.out.println("Student ID: " + studentId);
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    public static int loginUser(String usernameOrEmail, String password) {

        String sql = """
            SELECT users.id, users.password_hash, students.student_id
            FROM users
            INNER JOIN students
                ON users.id = students.user_id
            WHERE users.username = ? OR users.email = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);

            try (ResultSet result = stmt.executeQuery()) {

                if (result.next()) {

                    String storedHash =
                        result.getString("password_hash");

                    if (BCrypt.checkpw(password, storedHash)) {
                        return result.getInt("student_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return -1;
    }
}

