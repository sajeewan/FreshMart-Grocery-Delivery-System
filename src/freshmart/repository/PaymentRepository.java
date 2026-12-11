package freshmart.repository;

import freshmart.enums.PaymentMethod;
import freshmart.enums.PaymentStatus;
import freshmart.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class PaymentRepository {

    public void insert(Connection connection, Payment payment) throws SQLException {
        String sql = """
                INSERT INTO payments (order_id, method, status, amount, paid_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, payment.getOrderId());
            statement.setString(2, payment.getMethod().name());
            statement.setString(3, payment.getStatus().name());
            statement.setDouble(4, payment.getAmount());
            if (payment.getPaidAt() == null) {
                statement.setTimestamp(5, null);
            } else {
                statement.setTimestamp(5, Timestamp.valueOf(payment.getPaidAt()));
            }
            statement.executeUpdate();
        }
    }

    public Payment createPaidPayment(int orderId, PaymentMethod method, double amount) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.PAID);
        payment.setAmount(amount);
        payment.setPaidAt(LocalDateTime.now());
        return payment;
    }
}