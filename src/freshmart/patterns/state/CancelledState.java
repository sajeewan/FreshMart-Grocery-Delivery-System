package freshmart.patterns.state;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;

public class CancelledState implements OrderState {

    @Override
    public void cancel(DeliveryOrder order) {
        throw new IllegalStateException("Order is already cancelled.");
    }

    @Override
    public void moveToNextStatus(DeliveryOrder order) {
        throw new IllegalStateException("Cancelled orders cannot move to another status.");
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }
}