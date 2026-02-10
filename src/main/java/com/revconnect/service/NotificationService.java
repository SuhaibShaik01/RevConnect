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

    // ✅ DEFAULT constructor
    public NotificationService() {
        this(new NotificationDao(), new BlockService());
    }

    // ✅ TEST constructor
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

        // 🔒 Logical duplicate check
        if (notificationDao.existsUnread(userId, type, message)) {
            logger.info("Duplicate notification ignored: userId={}, type={}", userId, type);
            return;
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setMessage(message);

        notificationDao.addNotification(notification);
    }

    // ================= SAFE NOTIFICATION (🔥 THIS WAS MISSING) =================
    public void notifyUserSafe(int userId, String type, String message) {

        try {
            notifyUser(userId, type, message);
        } catch (Exception e) {
            // 🚨 DB UNIQUE constraint protection
            logger.warn(
                    "Notification skipped due to duplicate or constraint: userId={}, type={}",
                    userId, type
            );
        }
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