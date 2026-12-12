package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.enums.UserRole;
import freshmart.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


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

    public List<User> findAllCustomers() throws SQLException {
        return searchCustomers(null);
    }

    public List<User> searchCustomers(String searchText) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT user_id, full_name, email, password_hash, role,
                       nic, contact_number, delivery_address
                FROM users
                WHERE role = 'CUSTOMER'
                """);

        List<Object> params = new ArrayList<>();

        if (searchText != null && !searchText.isBlank()) {
            sql.append("""
                     AND (
                        LOWER(full_name) LIKE ?
                        OR LOWER(email) LIKE ?
                        OR LOWER(IFNULL(nic, '')) LIKE ?
                        OR LOWER(IFNULL(contact_number, '')) LIKE ?
                     )
                    """);
            String keyword = "%" + searchText.trim().toLowerCase() + "%";
            params.add(keyword);
            params.add(keyword);
            params.add(keyword);
            params.add(keyword);
        }

        sql.append(" ORDER BY user_id");

        List<User> customers = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    customers.add(mapUser(resultSet));
                }
            }
        }

        return customers;
    }

    public boolean emailExists(String email) throws SQLException {
        return valueExists("SELECT user_id FROM users WHERE email = ?", email);
    }

    public boolean emailExistsForOtherUser(String email, int userId) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE email = ? AND user_id <> ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean nicExists(String nic) throws SQLException {
        return valueExists("SELECT user_id FROM users WHERE nic = ?", nic);
    }

    public boolean nicExistsForOtherUser(String nic, int userId) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE nic = ? AND user_id <> ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nic);
            statement.setInt(2, userId);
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

    public void updateCustomer(User user) throws SQLException {
        String sql = """
                UPDATE users
                SET full_name = ?, email = ?, password_hash = ?,
                    nic = ?, contact_number = ?, delivery_address = ?
                WHERE user_id = ? AND role = 'CUSTOMER'
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getNic());
            statement.setString(5, user.getContactNumber());
            statement.setString(6, user.getDeliveryAddress());
            statement.setInt(7, user.getUserId());
            statement.executeUpdate();
        }
    }

    public void deleteCustomer(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ? AND role = 'CUSTOMER'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }

    public List<User> findAllAdmins() {
        String sql = """
                SELECT user_id, full_name, email, password_hash, role,
                       nic, contact_number, delivery_address
                FROM users
                WHERE role = 'ADMIN'
                ORDER BY user_id
                """;

        List<User> admins = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                admins.add(mapUser(resultSet));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load admins.", ex);
        }
        return admins;
    }

    private boolean valueExists(String sql, String value) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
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
