package freshmart.patterns.state;

import freshmart.enums.OrderStatus;

public final class OrderStateFactory {

    private OrderStateFactory() {
    }

    public static OrderState from(OrderStatus status) {
        return switch (status) {
            case PLACED -> new PlacedState();
            case OUT_FOR_DELIVERY -> new OutForDeliveryState();
            case DELIVERED -> new DeliveredState();
            case CANCELLED -> new CancelledState();
        };
    }
}