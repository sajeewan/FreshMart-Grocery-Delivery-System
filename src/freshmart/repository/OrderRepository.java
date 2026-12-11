package freshmart.repository;

import freshmart.enums.PaymentStatus;
import freshmart.model.DeliveryOrder;
import freshmart.model.OrderItem;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderRepository {

    public int insertOrder(Connection connection, DeliveryOrder order) throws SQLException {
        String sql = """
                INSERT INTO orders (
                    customer_id, delivery_date, time_slot, status,
                    product_total, discount_amount, delivery_fee, tax_amount,
                    final_amount, payment_status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, order.getCustomerId());
            statement.setDate(2, Date.valueOf(order.getDeliveryDate()));
            statement.setString(3, order.getTimeSlot());
            statement.setString(4, order.getStatus().name());
            statement.setDouble(5, order.getProductTotal());
            statement.setDouble(6, order.getDiscountAmount());
            statement.setDouble(7, order.getDeliveryFee());
            statement.setDouble(8, order.getTaxAmount());
            statement.setDouble(9, order.getFinalAmount());
            statement.setString(10, order.getPaymentStatus().name());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Failed to get order id.");
                }
                return keys.getInt(1);
            }
        }
    }

    public void insertOrderItem(Connection connection, int orderId, OrderItem item) throws SQLException {
        String sql = """
                INSERT INTO order_items (
                    order_id, product_id, product_name, category_name,
                    quantity, unit_price, line_total
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, item.getProductId());
            statement.setString(3, item.getProductName());
            statement.setString(4, item.getCategoryName());
            statement.setInt(5, item.getQuantity());
            statement.setDouble(6, item.getUnitPrice());
            statement.setDouble(7, item.getLineTotal());
            statement.executeUpdate();
        }
    }

    public void updatePaymentStatus(Connection connection, int orderId, PaymentStatus status)
            throws SQLException {
        String sql = "UPDATE orders SET payment_status = ? WHERE order_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, orderId);
            statement.executeUpdate();
        }
    }
}