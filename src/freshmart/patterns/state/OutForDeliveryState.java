package freshmart.patterns.state;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;

public class OutForDeliveryState implements OrderState {

    @Override
    public void cancel(DeliveryOrder order) {
        throw new IllegalStateException("Cannot cancel after the order is Out for Delivery.");
    }

    @Override
    public void moveToNextStatus(DeliveryOrder order) {
        order.setStatus(OrderStatus.DELIVERED);
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.OUT_FOR_DELIVERY;
    }
}