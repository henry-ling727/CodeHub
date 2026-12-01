"import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

public class Register {

public static void main(String[] args) {

    boolean result = registerStudent(
        "testuser01",
        "test@example.com",
        "TestPassword123",
        "Juan",
        "Dela Cruz",
        "2026-00001",
        "BSIT",
        1
    );

    System.out.println("Registration successful: " + result);
}
    public static boolean registerStudent(
            String username,
            String email,
            String password,
            String firstName,
            String lastName,
            String studentNumber,
            String course,
            int yearLevel) {

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        String userSQL = """
            INSERT INTO users (username, email, password_hash, role)
            VALUES (?, ?, ?, 'student')
            """;

        String studentSQL = """
            INSERT INTO students
            (user_id, first_name, last_name, student_number, course, year_level)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement userStmt =
                        connection.prepareStatement(userSQL,
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    userStmt.setString(1, username);
                    userStmt.setString(2, email);
                    userStmt.setString(3, hashedPassword);

                    userStmt.executeUpdate();

                    try (var keys = userStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("User ID was not generated.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement studentStmt =
                        connection.prepareStatement(studentSQL)) {

                    studentStmt.setInt(1, userId);
                    studentStmt.setString(2, firstName);
                    studentStmt.setString(3, lastName);
                    studentStmt.setString(4, studentNumber);
                    studentStmt.setString(5, course);
                    studentStmt.setInt(6, yearLevel);

                    studentStmt.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Registration failed: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }
}