package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.enums.UserRole;
import freshmart.model.Notification;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public void save(Notification notification) {
        String sql = """
                INSERT INTO notifications (customer_id, order_id, recipient_role, message, is_read)
                VALUES (?, ?, ?, ?, FALSE)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notification.getUserId());
            statement.setInt(2, notification.getOrderId());
            statement.setString(3, notification.getRecipientRole().name());
            statement.setString(4, notification.getMessage());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save notification: " + ex.getMessage(), ex);
        }
    }

    public List<Notification> findUnreadByUserId(int userId) throws SQLException {
        String sql = """
                SELECT notification_id, customer_id, order_id, recipient_role, message, is_read, created_at
                FROM notifications
                WHERE customer_id = ? AND is_read = FALSE
                ORDER BY notification_id DESC
                """;

        List<Notification> list = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public List<Notification> findUnreadByRole(UserRole role) throws SQLException {
        String sql = """
                SELECT notification_id, customer_id, order_id, recipient_role, message, is_read, created_at
                FROM notifications
                WHERE recipient_role = ? AND is_read = FALSE
                ORDER BY notification_id DESC
                """;

        List<Notification> list = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public void markRead(int notificationId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notificationId);
            statement.executeUpdate();
        }
    }

    private Notification map(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("customer_id"));
        n.setOrderId(rs.getInt("order_id"));
        n.setRecipientRole(UserRole.valueOf(rs.getString("recipient_role")));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getBoolean("is_read"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            n.setCreatedAt(createdAt.toLocalDateTime());
        }
        return n;
    }
}