package com.revconnect.service;

import com.revconnect.dao.FollowDao;
import com.revconnect.dao.UserDao;
import com.revconnect.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowServiceTest {

    @Mock
    private FollowDao followDao;

    @Mock
    private UserDao userDao;

    @Mock
    private BlockService blockService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FollowService followService;

    @Test
    void followUser_success() throws Exception {
        User user = new User();
        user.setUserId(2);

        when(userDao.getUserById(2)).thenReturn(user);
        when(blockService.isBlocked(1, 2)).thenReturn(false);
        when(blockService.isBlocked(2, 1)).thenReturn(false);
        when(followDao.isFollowing(1, 2)).thenReturn(false);

        followService.followUser(1, 2);

        verify(followDao).follow(1, 2);
        verify(notificationService).notifyUser(
                eq(2), eq("FOLLOW"), anyString()
        );
    }

    @Test
    void followUser_alreadyFollowing() throws Exception {
        when(userDao.getUserById(2)).thenReturn(new User());
        when(followDao.isFollowing(1, 2)).thenReturn(true);

        Exception ex = assertThrows(
                Exception.class,
                () -> followService.followUser(1, 2)
        );

        assertEquals("Already following this user", ex.getMessage());
    }

    @Test
    void unfollowUser_success() throws Exception {
        when(followDao.isFollowing(1, 2)).thenReturn(true);

        followService.unfollowUser(1, 2);

        verify(followDao).unfollow(1, 2);
    }

    @Test
    void getFollowers_invalidUser() {
        Exception ex = assertThrows(
                Exception.class,
                () -> followService.getFollowers(0)
        );

        assertEquals("Invalid user", ex.getMessage());
    }
}