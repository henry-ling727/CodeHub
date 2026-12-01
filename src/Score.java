import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Score {

    // Save a score using the existing scores table.
    public static boolean saveScore(int studentId, int totalScore) {
        String sql = """
            INSERT INTO scores (student_id, total_score)
            VALUES (?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, totalScore);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error saving score: " + e.getMessage());
            return false;
        }
    }

    public static void displayScores(int studentId) {
        String sql = """
            SELECT score_id, total_score, date_taken
            FROM scores
            WHERE student_id = ?
            ORDER BY date_taken DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);

            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    System.out.println("Score: " + result.getInt("total_score")
                        + " | Date: " + result.getTimestamp("date_taken"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error displaying scores: " + e.getMessage());
        }
    }
}
