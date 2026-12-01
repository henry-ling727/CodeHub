import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Category {

    public static void displayCategories() {
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                System.out.println(result.getInt("category_id") + ". "
                    + result.getString("category_name"));
            }
        } catch (SQLException e) {
            System.out.println("Error displaying categories: " + e.getMessage());
        }
    }
}
