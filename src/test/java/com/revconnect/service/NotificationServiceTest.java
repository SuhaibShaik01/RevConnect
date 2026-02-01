package com.revconnect.service;

import com.revconnect.dao.NotificationDao;
import com.revconnect.model.Notification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationDao notificationDao;

    @Mock
    private BlockService blockService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void notifyUser_success() throws Exception {
        when(notificationDao.existsUnread(1, "LIKE", "New like"))
                .thenReturn(false);

        notificationService.notifyUser(1, "LIKE", "New like");

        verify(notificationDao).addNotification(any(Notification.class));
    }

    @Test
    void notifyUser_duplicateSkipped() throws Exception {
        when(notificationDao.existsUnread(1, "LIKE", "New like"))
                .thenReturn(true);

        notificationService.notifyUser(1, "LIKE", "New like");

        verify(notificationDao, never()).addNotification(any());
    }

    @Test
    void notifyUser_invalidUser() {
        Exception ex = assertThrows(
                Exception.class,
                () -> notificationService.notifyUser(0, "LIKE", "msg")
        );

        assertEquals("Invalid user", ex.getMessage());
    }

    @Test
    void getNotifications_success() throws Exception {
        when(notificationDao.getNotificationsByUser(1))
                .thenReturn(List.of());

        List<?> result = notificationService.getNotifications(1);

        assertNotNull(result);
    }

    @Test
    void getUnreadCount_success() throws Exception {
        when(notificationDao.getUnreadCount(1)).thenReturn(3);

        int count = notificationService.getUnreadCount(1);

        assertEquals(3, count);
    }

    @Test
    void markAllAsRead_success() throws Exception {
        notificationService.markAllAsRead(1);

        verify(notificationDao).markAllAsRead(1);
    }
}