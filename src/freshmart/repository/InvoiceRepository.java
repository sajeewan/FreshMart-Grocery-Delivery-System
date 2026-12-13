package freshmart.repository;

import freshmart.database.DBConnection;
import freshmart.model.Invoice;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class InvoiceRepository {

    public Invoice createForOrder(Connection connection, int orderId) throws SQLException {
        String invoiceNumber = "INV-"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + orderId;

        String sql = """
                INSERT INTO invoices (order_id, invoice_number)
                VALUES (?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, orderId);
            statement.setString(2, invoiceNumber);
            statement.executeUpdate();

            Invoice invoice = new Invoice();
            invoice.setOrderId(orderId);
            invoice.setInvoiceNumber(invoiceNumber);
            invoice.setGeneratedAt(java.time.LocalDateTime.now());

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    invoice.setInvoiceId(keys.getInt(1));
                }
            }
            return invoice;
        }
    }

    public Invoice findByOrderId(int orderId) throws SQLException {
        String sql = """
                SELECT invoice_id, order_id, invoice_number, generated_at
                FROM invoices
                WHERE order_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return map(rs);
            }
        }
    }

    private Invoice map(ResultSet rs) throws SQLException {
        Invoice invoice = new Invoice();
        invoice.setInvoiceId(rs.getInt("invoice_id"));
        invoice.setOrderId(rs.getInt("order_id"));
        invoice.setInvoiceNumber(rs.getString("invoice_number"));
        Timestamp generatedAt = rs.getTimestamp("generated_at");
        if (generatedAt != null) {
            invoice.setGeneratedAt(generatedAt.toLocalDateTime());
        }
        return invoice;
    }
}