package com.revconnect.dao;

import com.revconnect.model.Notification;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {

    private static final Logger logger =
            LogManager.getLogger(NotificationDao.class);

    public void addNotification(Notification notification) throws SQLException {

        String sql = """
            INSERT INTO notifications (user_id, type, message, is_read)
            VALUES (?, ?, ?, 'N')
        """;

        logger.info("Adding notification: userId={}, type={}, message={}",
                notification.getUserId(),
                notification.getType(),
                notification.getMessage());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getType());
            ps.setString(3, notification.getMessage());

            ps.executeUpdate();

            logger.info("Notification added successfully for userId={}",
                    notification.getUserId());

        } catch (SQLException e) {
            logger.error("Error adding notification for userId={}",
                    notification.getUserId(), e);
            throw e;
        }
    }

    public List<Notification> getNotificationsByUser(int userId) throws SQLException {

        String sql = """
            SELECT *
            FROM notifications
            WHERE user_id = ?
            ORDER BY created_at DESC
        """;

        logger.info("Fetching notifications for userId={}", userId);

        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                notifications.add(map(rs));
            }

            logger.info("Notifications fetched: userId={}, count={}",
                    userId, notifications.size());

        } catch (SQLException e) {
            logger.error("Error fetching notifications for userId={}", userId, e);
            throw e;
        }

        return notifications;
    }

    public int getUnreadCount(int userId) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM notifications
            WHERE user_id = ? AND is_read = 'N'
        """;

        logger.info("Fetching unread notification count for userId={}", userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                logger.info("Unread notification count: userId={}, count={}",
                        userId, count);
                return count;
            }

        } catch (SQLException e) {
            logger.error("Error fetching unread count for userId={}", userId, e);
            throw e;
        }

        return 0;
    }

    // 🔥 mark ONLY unread & return count
    public int markAllAsRead(int userId) throws SQLException {

        String sql = """
            UPDATE notifications
            SET is_read = 'Y'
            WHERE user_id = ? AND is_read = 'N'
        """;

        logger.info("Marking all notifications as read for userId={}", userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            int updated = ps.executeUpdate();

            if (updated == 0) {
                logger.warn("No unread notifications to mark as read for userId={}",
                        userId);
            } else {
                logger.info("Notifications marked as read: userId={}, count={}",
                        userId, updated);
            }

            return updated;

        } catch (SQLException e) {
            logger.error("Error marking notifications as read for userId={}",
                    userId, e);
            throw e;
        }
    }

    private Notification map(ResultSet rs) throws SQLException {

        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("user_id"));
        n.setType(rs.getString("type"));
        n.setMessage(rs.getString("message"));
        n.setRead("Y".equals(rs.getString("is_read")));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            n.setCreatedAt(ts.toLocalDateTime());
        }

        return n;
    }

    public boolean existsUnread(int userId, String type, String message)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM notifications
            WHERE user_id = ?
              AND type = ?
              AND message = ?
              AND is_read = 'N'
        """;

        logger.info("Checking duplicate unread notification: userId={}, type={}, message={}",
                userId, type, message);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setString(3, message);

            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();

            if (exists) {
                logger.warn("Duplicate unread notification detected: userId={}, type={}",
                        userId, type);
            }

            return exists;

        } catch (SQLException e) {
            logger.error("Error checking duplicate notification: userId={}, type={}",
                    userId, type, e);
            throw e;
        }
    }
}