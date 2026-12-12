package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.enums.OrderStatus;
import freshmart.enums.PaymentStatus;
import freshmart.model.DeliveryOrder;
import freshmart.model.OrderItem;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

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

    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, orderId);
            statement.executeUpdate();
        }
    }

    public DeliveryOrder findById(int orderId) throws SQLException {
        String sql = """
                SELECT o.order_id, o.customer_id, u.full_name, u.email, u.delivery_address,
                       o.delivery_date, o.time_slot, o.status, o.payment_status,
                       o.product_total, o.discount_amount, o.delivery_fee, o.tax_amount, o.final_amount
                FROM orders o
                INNER JOIN users u ON u.user_id = o.customer_id
                WHERE o.order_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                DeliveryOrder order = mapOrder(rs);
                order.setItems(findItems(connection, orderId));
                return order;
            }
        }
    }

    public List<DeliveryOrder> findByCustomerId(int customerId) throws SQLException {
        String sql = """
                SELECT o.order_id, o.customer_id, u.full_name, u.email, u.delivery_address,
                       o.delivery_date, o.time_slot, o.status, o.payment_status,
                       o.product_total, o.discount_amount, o.delivery_fee, o.tax_amount, o.final_amount
                FROM orders o
                INNER JOIN users u ON u.user_id = o.customer_id
                WHERE o.customer_id = ?
                ORDER BY o.order_id DESC
                """;
        return findList(sql, customerId);
    }

    public List<DeliveryOrder> findAll() throws SQLException {
        String sql = """
                SELECT o.order_id, o.customer_id, u.full_name, u.email, u.delivery_address,
                       o.delivery_date, o.time_slot, o.status, o.payment_status,
                       o.product_total, o.discount_amount, o.delivery_fee, o.tax_amount, o.final_amount
                FROM orders o
                INNER JOIN users u ON u.user_id = o.customer_id
                ORDER BY o.order_id DESC
                """;

        List<DeliveryOrder> orders = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                DeliveryOrder order = mapOrder(rs);
                order.setItems(findItems(connection, order.getOrderId()));
                orders.add(order);
            }
        }
        return orders;
    }

    private List<DeliveryOrder> findList(String sql, int customerId) throws SQLException {
        List<DeliveryOrder> orders = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    DeliveryOrder order = mapOrder(rs);
                    order.setItems(findItems(connection, order.getOrderId()));
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    private List<OrderItem> findItems(Connection connection, int orderId) throws SQLException {
        String sql = """
                SELECT order_item_id, order_id, product_id, product_name, category_name,
                       quantity, unit_price, line_total
                FROM order_items
                WHERE order_id = ?
                """;

        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setCategoryName(rs.getString("category_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setLineTotal(rs.getDouble("line_total"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private DeliveryOrder mapOrder(ResultSet rs) throws SQLException {
        DeliveryOrder order = new DeliveryOrder();
        order.setOrderId(rs.getInt("order_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setCustomerName(rs.getString("full_name"));
        order.setCustomerEmail(rs.getString("email"));
        order.setCustomerAddress(rs.getString("delivery_address"));
        order.setDeliveryDate(rs.getDate("delivery_date").toLocalDate());
        order.setTimeSlot(rs.getString("time_slot"));
        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        order.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
        order.setProductTotal(rs.getDouble("product_total"));
        order.setDiscountAmount(rs.getDouble("discount_amount"));
        order.setDeliveryFee(rs.getDouble("delivery_fee"));
        order.setTaxAmount(rs.getDouble("tax_amount"));
        order.setFinalAmount(rs.getDouble("final_amount"));
        return order;
    }
}