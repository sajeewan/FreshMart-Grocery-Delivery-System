package freshmart.patterns.observer;

import freshmart.model.DeliveryOrder;
import java.util.ArrayList;
import java.util.List;

public class OrderSubject {

    private final List<OrderObserver> observers = new ArrayList<>();

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(DeliveryOrder order, String message) {
        for (OrderObserver observer : observers) {
            observer.update(order, message);
        }
    }
}