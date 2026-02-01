package com.revconnect.service;

import com.revconnect.dao.NotificationDao;
import com.revconnect.model.Notification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class NotificationService {

    private static final Logger logger =
            LogManager.getLogger(NotificationService.class);

    private final NotificationDao notificationDao;
    private final BlockService blockService;

    // ✅ DEFAULT constructor (for application)
    public NotificationService() {
        this(new NotificationDao(), new BlockService());
    }

    // ✅ TEST constructor (for Mockito)
    public NotificationService(
            NotificationDao notificationDao,
            BlockService blockService
    ) {
        this.notificationDao = notificationDao;
        this.blockService = blockService;
    }

    // ================= CREATE NOTIFICATION =================
    public void notifyUser(int userId, String type, String message)
            throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }
        if (type == null || type.isBlank()) {
            throw new Exception("Notification type is required");
        }
        if (message == null || message.isBlank()) {
            throw new Exception("Notification message is required");
        }

        if (notificationDao.existsUnread(userId, type, message)) {
            return; // duplicate prevention
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setMessage(message);

        notificationDao.addNotification(notification);
    }

    // ================= GET NOTIFICATIONS =================
    public List<Notification> getNotifications(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return notificationDao.getNotificationsByUser(userId);
    }

    // ================= UNREAD COUNT =================
    public int getUnreadCount(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return notificationDao.getUnreadCount(userId);
    }

    // ================= MARK AS READ =================
    public void markAllAsRead(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        notificationDao.markAllAsRead(userId);
    }
}