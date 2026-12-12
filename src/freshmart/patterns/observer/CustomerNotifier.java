package freshmart.patterns.observer;

import freshmart.enums.UserRole;
import freshmart.model.DeliveryOrder;
import freshmart.model.Notification;
import freshmart.repository.NotificationRepository;

public class CustomerNotifier implements OrderObserver {

    private final NotificationRepository notificationRepository = new NotificationRepository();

    @Override
    public void update(DeliveryOrder order, String message) {
        Notification notification = new Notification();
        notification.setUserId(order.getCustomerId());
        notification.setOrderId(order.getOrderId());
        notification.setRecipientRole(UserRole.CUSTOMER);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}