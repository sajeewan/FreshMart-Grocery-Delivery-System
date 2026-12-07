package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.enums.UserRole;
import freshmart.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class UserRepository {

    public User findByEmail(String email) throws SQLException {
        String sql = """
                SELECT user_id, full_name, email, password_hash, role,
                       nic, contact_number, delivery_address
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(resultSet);
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean nicExists(String nic) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE nic = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nic);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public void addCustomer(User user) throws SQLException {
        String sql = """
                INSERT INTO users (
                    full_name, email, password_hash, role,
                    nic, contact_number, delivery_address
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, UserRole.CUSTOMER.name());
            statement.setString(5, user.getNic());
            statement.setString(6, user.getContactNumber());
            statement.setString(7, user.getDeliveryAddress());
            statement.executeUpdate();
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setUserId(resultSet.getInt("user_id"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setRole(UserRole.valueOf(resultSet.getString("role")));
        user.setNic(resultSet.getString("nic"));
        user.setContactNumber(resultSet.getString("contact_number"));
        user.setDeliveryAddress(resultSet.getString("delivery_address"));
        return user;
    }
}
