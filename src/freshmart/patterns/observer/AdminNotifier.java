package freshmart.patterns.observer;

import freshmart.enums.UserRole;
import freshmart.model.DeliveryOrder;
import freshmart.model.Notification;
import freshmart.model.User;
import freshmart.repository.NotificationRepository;
import freshmart.repository.UserRepository;
import java.util.List;

public class AdminNotifier implements OrderObserver {

    private final NotificationRepository notificationRepository = new NotificationRepository();
    private final UserRepository userRepository = new UserRepository();

    @Override
    public void update(DeliveryOrder order, String message) {
        List<User> admins = userRepository.findAllAdmins();
        for (User admin : admins) {
            Notification notification = new Notification();
            notification.setUserId(admin.getUserId());
            notification.setOrderId(order.getOrderId());
            notification.setRecipientRole(UserRole.ADMIN);
            notification.setMessage(message);
            notificationRepository.save(notification);
        }
    }
}