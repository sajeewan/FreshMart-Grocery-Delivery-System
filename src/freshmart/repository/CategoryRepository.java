package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    public List<Category> findAll() throws SQLException {
        String sql = """
                SELECT category_id, category_name, delivery_fee,
                       minimum_order, discount_rate, tax_rate
                FROM categories
                ORDER BY category_name
                """;

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Category category = new Category();
                category.setCategoryId(resultSet.getInt("category_id"));
                category.setCategoryName(resultSet.getString("category_name"));
                category.setDeliveryFee(resultSet.getDouble("delivery_fee"));
                category.setMinimumOrder(resultSet.getDouble("minimum_order"));
                category.setDiscountRate(resultSet.getDouble("discount_rate"));
                category.setTaxRate(resultSet.getDouble("tax_rate"));
                categories.add(category);
            }
        }

        return categories;
    }
}
