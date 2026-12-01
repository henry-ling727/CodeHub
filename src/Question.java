import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Question {

    // Add a question to a category. Returns the new question ID, or -1 if it fails.
    public static int addQuestion(String questionText, String questionType,
                                  int points, int categoryId) {
        String sql = """
            INSERT INTO questions
                (question_text, question_type, points, category_id)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                 sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, questionText);
            stmt.setString(2, questionType);
            stmt.setInt(3, points);
            stmt.setInt(4, categoryId);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error adding question: " + e.getMessage());
        }
        return -1;
    }

    // Display every question.
    public static void displayQuestions() {
        String sql = "SELECT * FROM questions ORDER BY question_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                printQuestion(result);
            }
        } catch (SQLException e) {
            System.out.println("Error displaying questions: " + e.getMessage());
        }
    }

    // Display questions belonging to one category.
    public static void displayQuestionsByCategory(int categoryId) {
        String sql = """
            SELECT * FROM questions
            WHERE category_id = ?
            ORDER BY question_id
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    printQuestion(result);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error displaying questions: " + e.getMessage());
        }
    }

    // Retrieve up to 20 random questions from a category.
    public static void displayRandomQuizQuestions(int categoryId) {
        String sql = """
            SELECT * FROM questions
            WHERE category_id = ?
            ORDER BY RAND()
            LIMIT 20
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    printQuestion(result);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving quiz questions: " + e.getMessage());
        }
    }

    private static void printQuestion(ResultSet result) throws SQLException {
        System.out.println("Question ID: " + result.getInt("question_id"));
        System.out.println("Question: " + result.getString("question_text"));
        System.out.println("Type: " + result.getString("question_type"));
        System.out.println("Points: " + result.getInt("points"));
        System.out.println("--------------------");
    }
}
