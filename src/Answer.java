import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Answer {

    // Add an answer choice to a question.
    public static boolean addAnswer(int questionId, String answerText,
                                    boolean isCorrect) {
        String sql = """
            INSERT INTO answers (question_id, answer_text, is_correct)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            stmt.setString(2, answerText);
            stmt.setBoolean(3, isCorrect);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error adding answer: " + e.getMessage());
            return false;
        }
    }

    // Display answer choices without revealing which one is correct.
    public static void displayAnswers(int questionId) {
        displayAnswerChoices(questionId);
    }

    public static void displayAnswerChoices(int questionId) {
        String sql = """
            SELECT answer_id, answer_text
            FROM answers
            WHERE question_id = ?
            ORDER BY answer_id
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);

            try (ResultSet result = stmt.executeQuery()) {
                int choice = 1;
                while (result.next()) {
                    System.out.println(choice + ". " + result.getString("answer_text"));
                    choice++;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error displaying choices: " + e.getMessage());
        }
    }

    // Check a student's selected answer by answer ID.
    public static boolean checkAnswerById(int questionId, int answerId) {
        String sql = """
            SELECT is_correct
            FROM answers
            WHERE question_id = ? AND answer_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            stmt.setInt(2, answerId);

            try (ResultSet result = stmt.executeQuery()) {
                return result.next() && result.getBoolean("is_correct");
            }
        } catch (SQLException e) {
            System.out.println("Error checking answer: " + e.getMessage());
            return false;
        }
    }

    // Check a student's typed answer against the correct answer text.
    public static boolean checkAnswer(int questionId, String studentAnswer) {
        if (studentAnswer == null) return false;

        String sql = """
            SELECT answer_text
            FROM answers
            WHERE question_id = ? AND is_correct = TRUE
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, questionId);

            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    String correctAnswer = result.getString("answer_text");
                    if (correctAnswer.trim().equalsIgnoreCase(studentAnswer.trim())) {
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking answer: " + e.getMessage());
        }
        return false;
    }
}
