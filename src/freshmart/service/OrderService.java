package freshmart.service;

import freshmart.database.DBConnection;
import freshmart.enums.OrderStatus;
import freshmart.enums.PaymentMethod;
import freshmart.enums.PaymentStatus;
import freshmart.enums.StockStatus;
import freshmart.model.BuyNowSelection;
import freshmart.model.DeliveryOrder;
import freshmart.model.Invoice;
import freshmart.model.OrderItem;
import freshmart.model.Payment;
import freshmart.model.Product;
import freshmart.model.User;
import freshmart.patterns.builder.OrderBuilder;
import freshmart.patterns.decorator.BillCalculator;
import freshmart.patterns.observer.AdminNotifier;
import freshmart.patterns.observer.CustomerNotifier;
import freshmart.patterns.observer.OrderSubject;
import freshmart.patterns.state.OrderState;
import freshmart.patterns.state.OrderStateFactory;
import freshmart.repository.InvoiceRepository;
import freshmart.repository.OrderRepository;
import freshmart.repository.PaymentRepository;
import freshmart.repository.ProductRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class OrderService {

    private final OrderRepository orderRepository = new OrderRepository();
    private final ProductRepository productRepository = new ProductRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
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

                Invoice invoice = invoiceRepository.createForOrder(connection, orderId);
                invoice.setOrder(order);

                connection.commit();

                notifyOrderPlaced(order);

                PlaceOrderResult result = new PlaceOrderResult();
                result.order = order;
                result.payment = payment;
                result.invoice = invoice;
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

    public List<DeliveryOrder> getAllOrders() {
        try {
            return orderRepository.findAll();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load orders.", ex);
        }
    }

    public List<DeliveryOrder> getCustomerOrders(int customerId) {
        try {
            return orderRepository.findByCustomerId(customerId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load orders.", ex);
        }
    }

    public DeliveryOrder getOrder(int orderId) {
        try {
            return orderRepository.findById(orderId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load order.", ex);
        }
    }

    public void advanceOrderStatus(int orderId) {
        DeliveryOrder order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }

        OrderState state = OrderStateFactory.from(order.getStatus());
        state.moveToNextStatus(order);

        try {
            orderRepository.updateStatus(orderId, order.getStatus());
            notifyCustomerStatus(
                    order,
                    "Order #" + orderId + " status updated to "
                            + order.getStatus().getDisplayName() + "."
            );
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update order status.", ex);
        }
    }

    /**
     * Allowed next statuses for the State pattern dropdown.
     */
    public List<OrderStatus> getAllowedNextStatuses(OrderStatus current) {
        List<OrderStatus> allowed = new ArrayList<>();
        if (current == OrderStatus.PLACED) {
            allowed.add(OrderStatus.OUT_FOR_DELIVERY);
            allowed.add(OrderStatus.CANCELLED);
        } else if (current == OrderStatus.OUT_FOR_DELIVERY) {
            allowed.add(OrderStatus.DELIVERED);
        }
        return allowed;
    }

    public void updateOrderStatus(int orderId, OrderStatus targetStatus) {
        DeliveryOrder order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }
        if (targetStatus == null) {
            throw new IllegalArgumentException("Please select a status.");
        }
        if (order.getStatus() == targetStatus) {
            throw new IllegalArgumentException("Order is already " + targetStatus.getDisplayName() + ".");
        }
        if (!getAllowedNextStatuses(order.getStatus()).contains(targetStatus)) {
            throw new IllegalStateException(
                    "Cannot change from " + order.getStatus().getDisplayName()
                            + " to " + targetStatus.getDisplayName() + "."
            );
        }

        if (targetStatus == OrderStatus.CANCELLED) {
            cancelOrder(orderId);
            return;
        }

        OrderState state = OrderStateFactory.from(order.getStatus());
        if (targetStatus == OrderStatus.OUT_FOR_DELIVERY
                || targetStatus == OrderStatus.DELIVERED) {
            state.moveToNextStatus(order);
            if (order.getStatus() != targetStatus) {
                throw new IllegalStateException("Status change failed.");
            }
        }

        try {
            orderRepository.updateStatus(orderId, order.getStatus());
            notifyCustomerStatus(
                    order,
                    "Order #" + orderId + " status updated to "
                            + order.getStatus().getDisplayName() + "."
            );
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update order status.", ex);
        }
    }

    public void cancelOrderByCustomer(int orderId, int customerId) {
        DeliveryOrder order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }
        if (order.getCustomerId() != customerId) {
            throw new IllegalStateException("You can only cancel your own orders.");
        }
        cancelOrder(orderId, true);
    }

    public void cancelOrder(int orderId) {
        cancelOrder(orderId, false);
    }

    private void cancelOrder(int orderId, boolean cancelledByCustomer) {
        DeliveryOrder order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }

        OrderState state = OrderStateFactory.from(order.getStatus());
        state.cancel(order);

        try {
            orderRepository.updateStatus(orderId, order.getStatus());
            restoreStock(order);

            if (cancelledByCustomer) {
                notifyCustomerAndAdmin(
                        order,
                        "Order #" + orderId + " was cancelled by the customer."
                );
            } else {
                notifyCustomerStatus(order, "Order #" + orderId + " was cancelled.");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not cancel order.", ex);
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

    private void restoreStock(DeliveryOrder order) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                for (OrderItem item : order.getItems()) {
                    Product product = productRepository.findById(item.getProductId());
                    int restored = product.getStockQuantity() + item.getQuantity();
                    productRepository.updateStock(
                            connection,
                            product.getProductId(),
                            restored,
                            StockStatus.fromQuantity(restored)
                    );
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void notifyOrderPlaced(DeliveryOrder order) {
        OrderSubject subject = new OrderSubject();
        subject.addObserver(new CustomerNotifier());
        subject.addObserver(new AdminNotifier());
        subject.notifyObservers(
                order,
                "Order #" + order.getOrderId() + " placed. Final amount LKR "
                        + String.format("%.2f", order.getFinalAmount()) + "."
        );
    }

    private void notifyCustomerStatus(DeliveryOrder order, String message) {
        OrderSubject subject = new OrderSubject();
        subject.addObserver(new CustomerNotifier());
        subject.notifyObservers(order, message);
    }

    private void notifyCustomerAndAdmin(DeliveryOrder order, String message) {
        OrderSubject subject = new OrderSubject();
        subject.addObserver(new CustomerNotifier());
        subject.addObserver(new AdminNotifier());
        subject.notifyObservers(order, message);
    }

    public Invoice getInvoiceForOrder(int orderId) {
        try {
            Invoice invoice = invoiceRepository.findByOrderId(orderId);
            if (invoice == null) {
                return null;
            }
            DeliveryOrder order = orderRepository.findById(orderId);
            invoice.setOrder(order);
            return invoice;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load invoice.", ex);
        }
    }

    public static class PlaceOrderResult {
        public DeliveryOrder order;
        public Payment payment;
        public Invoice invoice;
        public String billDescription;
    }
}