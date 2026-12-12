package freshmart.patterns.observer;

import freshmart.model.DeliveryOrder;

public interface OrderObserver {

    void update(DeliveryOrder order, String message);
}