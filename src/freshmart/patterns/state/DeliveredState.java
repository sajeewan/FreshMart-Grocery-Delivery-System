package freshmart.patterns.state;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;

public class DeliveredState implements OrderState {

    @Override
    public void cancel(DeliveryOrder order) {
        throw new IllegalStateException("Delivered orders cannot be cancelled.");
    }

    @Override
    public void moveToNextStatus(DeliveryOrder order) {
        throw new IllegalStateException("Delivered is the final status.");
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
    }
}