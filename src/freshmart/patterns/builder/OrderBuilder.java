package freshmart.patterns.builder;

import freshmart.enums.OrderStatus;
import freshmart.enums.StockStatus;
import freshmart.model.BuyNowSelection;
import freshmart.model.DeliveryOrder;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.model.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class OrderBuilder {

    private User customer;
    private Product product;
    private int quantity;
    private LocalDate deliveryDate;
    private String timeSlot;

    public OrderBuilder setCustomer(User customer) {
        this.customer = customer;
        return this;
    }

    public OrderBuilder setBuyNowSelection(BuyNowSelection selection) {
        if (selection != null && selection.hasSelection()) {
            this.product = selection.getProduct();
            this.quantity = selection.getQuantity();
        } else {
            this.product = null;
            this.quantity = 0;
        }
        return this;
    }

    public OrderBuilder setProduct(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        return this;
    }

    public OrderBuilder setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public OrderBuilder setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    public void validate() {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        if (product == null || quantity <= 0) {
            throw new IllegalArgumentException("Order must contain at least one product.");
        }
        if (deliveryDate == null) {
            throw new IllegalArgumentException("Please select a delivery date.");
        }
        if (!deliveryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Same-day delivery is not allowed. Choose a future date."
            );
        }
        if (timeSlot == null || timeSlot.isBlank()) {
            throw new IllegalArgumentException("Please select a delivery time slot.");
        }
        if (product.getStockStatus() == StockStatus.OUT_OF_STOCK) {
            throw new IllegalArgumentException(
                    "Product \"" + product.getProductName() + "\" is out of stock."
            );
        }
        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Not enough stock for \"" + product.getProductName() + "\"."
            );
        }
    }

    public DeliveryOrder build() {
        validate();

        DeliveryOrder order = new DeliveryOrder();
        order.setCustomerId(customer.getUserId());
        order.setCustomerName(customer.getFullName());
        order.setCustomerEmail(customer.getEmail());
        order.setCustomerAddress(customer.getDeliveryAddress());
        order.setDeliveryDate(deliveryDate);
        order.setTimeSlot(timeSlot.trim());
        order.setStatus(OrderStatus.PLACED);

        OrderItem item = new OrderItem();
        item.setProductId(product.getProductId());
        item.setProductName(product.getProductName());
        item.setCategoryName(product.getCategoryName());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getUnitPrice());
        item.setLineTotal(product.getUnitPrice() * quantity);

        List<OrderItem> items = new ArrayList<>();
        items.add(item);
        order.setItems(items);
        order.setProductTotal(item.getLineTotal());

        return order;
    }
}
