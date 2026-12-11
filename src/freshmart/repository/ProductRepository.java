package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.enums.StockStatus;
import freshmart.model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ProductRepository {

    public List<Product> findAll() throws SQLException {
        return search(null, null);
    }

    public List<Product> search(String searchText, Integer categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT p.product_id, p.category_id, c.category_name,
                       p.product_name, p.unit_price, p.stock_quantity, p.stock_status
                FROM products p
                INNER JOIN categories c ON c.category_id = p.category_id
                WHERE 1 = 1
                """);

        List<Object> params = new ArrayList<>();

        if (searchText != null && !searchText.isBlank()) {
            sql.append("""
                     AND (
                        LOWER(p.product_name) LIKE ?
                        OR CAST(p.product_id AS CHAR) = ?
                     )
                    """);
            String keyword = "%" + searchText.trim().toLowerCase() + "%";
            params.add(keyword);
            params.add(searchText.trim());
        }

        if (categoryId != null) {
            sql.append(" AND p.category_id = ? ");
            params.add(categoryId);
        }

        sql.append(" ORDER BY p.product_id");

        List<Product> products = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
        }

        return products;
    }

    public void add(Product product) throws SQLException {
        String sql = """
                INSERT INTO products (
                    category_id, product_name, unit_price, stock_quantity, stock_status
                ) VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, product.getCategoryId());
            statement.setString(2, product.getProductName());
            statement.setDouble(3, product.getUnitPrice());
            statement.setInt(4, product.getStockQuantity());
            statement.setString(5, product.getStockStatus().name());
            statement.executeUpdate();
        }
    }

    public void update(Product product) throws SQLException {
        String sql = """
                UPDATE products
                SET category_id = ?, product_name = ?, unit_price = ?,
                    stock_quantity = ?, stock_status = ?
                WHERE product_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, product.getCategoryId());
            statement.setString(2, product.getProductName());
            statement.setDouble(3, product.getUnitPrice());
            statement.setInt(4, product.getStockQuantity());
            statement.setString(5, product.getStockStatus().name());
            statement.setInt(6, product.getProductId());
            statement.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, productId);
            statement.executeUpdate();
        }
    }

    public Product findById(int productId) throws SQLException {
        String sql = """
                SELECT p.product_id, p.category_id, c.category_name,
                       p.product_name, p.unit_price, p.stock_quantity, p.stock_status
                FROM products p
                INNER JOIN categories c ON c.category_id = p.category_id
                WHERE p.product_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapProduct(resultSet);
            }
        }
    }

    public void updateStock(
            Connection connection,
            int productId,
            int stockQuantity,
            StockStatus stockStatus
    ) throws SQLException {
        String sql = """
                UPDATE products
                SET stock_quantity = ?, stock_status = ?
                WHERE product_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, stockQuantity);
            statement.setString(2, stockStatus.name());
            statement.setInt(3, productId);
            statement.executeUpdate();
        }
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setProductId(resultSet.getInt("product_id"));
        product.setCategoryId(resultSet.getInt("category_id"));
        product.setCategoryName(resultSet.getString("category_name"));
        product.setProductName(resultSet.getString("product_name"));
        product.setUnitPrice(resultSet.getDouble("unit_price"));
        product.setStockQuantity(resultSet.getInt("stock_quantity"));
        product.setStockStatus(StockStatus.valueOf(resultSet.getString("stock_status")));
        return product;
    }
}
