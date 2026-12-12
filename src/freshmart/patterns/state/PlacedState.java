package freshmart.patterns.state;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;

public class PlacedState implements OrderState {

    @Override
    public void cancel(DeliveryOrder order) {
        order.setStatus(OrderStatus.CANCELLED);
    }

    @Override
    public void moveToNextStatus(DeliveryOrder order) {
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PLACED;
    }
}