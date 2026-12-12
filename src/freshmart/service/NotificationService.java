package freshmart.service;

import freshmart.enums.UserRole;
import freshmart.model.Notification;
import freshmart.repository.NotificationRepository;
import java.sql.SQLException;
import java.util.List;

public class NotificationService {

    private final NotificationRepository notificationRepository = new NotificationRepository();

    public List<Notification> getUnreadForUser(int userId) {
        try {
            return notificationRepository.findUnreadByUserId(userId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load notifications.", ex);
        }
    }

    public List<Notification> getUnreadForAdmins() {
        try {
            return notificationRepository.findUnreadByRole(UserRole.ADMIN);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load admin notifications.", ex);
        }
    }

    public void markRead(int notificationId) {
        try {
            notificationRepository.markRead(notificationId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update notification.", ex);
        }
    }
}
