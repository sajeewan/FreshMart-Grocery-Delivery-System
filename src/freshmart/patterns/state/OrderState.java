package freshmart.patterns.state;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;

public interface OrderState {

    void cancel(DeliveryOrder order);

    void moveToNextStatus(DeliveryOrder order);

    OrderStatus getStatus();
}