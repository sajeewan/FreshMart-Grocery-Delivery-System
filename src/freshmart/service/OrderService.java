package freshmart.service;

import freshmart.database.DBConnection;
import freshmart.enums.OrderStatus;
import freshmart.enums.PaymentMethod;
import freshmart.enums.PaymentStatus;
import freshmart.enums.StockStatus;
import freshmart.model.BuyNowSelection;
import freshmart.model.DeliveryOrder;
import freshmart.model.OrderItem;
import freshmart.model.Payment;
import freshmart.model.Product;
import freshmart.model.User;
import freshmart.patterns.builder.OrderBuilder;
import freshmart.patterns.decorator.BillCalculator;
import freshmart.repository.OrderRepository;
import freshmart.repository.PaymentRepository;
import freshmart.repository.ProductRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Checkout flow: Builder -> Strategy/Decorator bill -> save -> simulated payment.
 */
public class OrderService {

    private final OrderRepository orderRepository = new OrderRepository();
    private final ProductRepository productRepository = new ProductRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final BillCalculator billCalculator = new BillCalculator();

    public PlaceOrderResult placeOrder(
            User customer,
            BuyNowSelection selection,
            LocalDate deliveryDate,
            String timeSlot,
            PaymentMethod paymentMethod
    ) {
        DeliveryOrder order = new OrderBuilder()
                .setCustomer(customer)
                .setBuyNowSelection(selection)
                .setDeliveryDate(deliveryDate)
                .setTimeSlot(timeSlot)
                .build();

        BillCalculator.BillResult bill = billCalculator.calculate(order.getItems());
        applyBill(order, bill);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                refreshStockCheck(selection);

                int orderId = orderRepository.insertOrder(connection, order);
                order.setOrderId(orderId);

                for (OrderItem item : order.getItems()) {
                    orderRepository.insertOrderItem(connection, orderId, item);
                    reduceStock(connection, item);
                }

                Payment payment = paymentRepository.createPaidPayment(
                        orderId,
                        paymentMethod,
                        order.getFinalAmount()
                );
                paymentRepository.insert(connection, payment);
                orderRepository.updatePaymentStatus(connection, orderId, PaymentStatus.PAID);
                order.setPaymentStatus(PaymentStatus.PAID);

                connection.commit();

                PlaceOrderResult result = new PlaceOrderResult();
                result.order = order;
                result.payment = payment;
                result.billDescription = bill.description;
                return result;
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not place order: " + ex.getMessage(), ex);
        }
    }

    private void applyBill(DeliveryOrder order, BillCalculator.BillResult bill) {
        order.setProductTotal(bill.productTotal);
        order.setDiscountAmount(bill.discountAmount);
        order.setDeliveryFee(bill.deliveryFee);
        order.setTaxAmount(bill.taxAmount);
        order.setFinalAmount(bill.finalAmount);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setStatus(OrderStatus.PLACED);
    }

    private void refreshStockCheck(BuyNowSelection selection) throws SQLException {
        Product latest = productRepository.findById(selection.getProduct().getProductId());
        if (latest == null) {
            throw new IllegalStateException("Product no longer exists.");
        }
        if (latest.getStockStatus() == StockStatus.OUT_OF_STOCK
                || latest.getStockQuantity() < selection.getQuantity()) {
            throw new IllegalStateException(
                    "Insufficient stock for \"" + latest.getProductName() + "\"."
            );
        }
        selection.set(latest, selection.getQuantity());
    }

    private void reduceStock(Connection connection, OrderItem item) throws SQLException {
        Product product = productRepository.findById(item.getProductId());
        int remaining = product.getStockQuantity() - item.getQuantity();
        if (remaining < 0) {
            throw new IllegalStateException("Stock became insufficient during checkout.");
        }
        productRepository.updateStock(
                connection,
                product.getProductId(),
                remaining,
                StockStatus.fromQuantity(remaining)
        );
    }

    public static class PlaceOrderResult {
        public DeliveryOrder order;
        public Payment payment;
        public String billDescription;
    }
}