package com.revconnect.service;

import com.revconnect.dao.LikeDao;
import com.revconnect.dao.PostDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {

    @Mock
    private LikeDao likeDao;

    @Mock
    private PostDao postDao;

    @Mock
    private BlockService blockService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LikeService likeService;

    @Test
    void likePost_success() throws Exception {
        when(postDao.getPostOwner(10)).thenReturn(2);
        when(blockService.isBlocked(1, 2)).thenReturn(false);
        when(blockService.isBlocked(2, 1)).thenReturn(false);
        when(likeDao.isPostLikedByUser(10, 1)).thenReturn(false);

        likeService.likePost(1, 10);

        verify(likeDao).likePost(1, 10);
    }

    @Test
    void likePost_alreadyLiked() throws Exception {
        when(postDao.getPostOwner(10)).thenReturn(2);
        when(likeDao.isPostLikedByUser(10, 1)).thenReturn(true);

        Exception ex = assertThrows(
                Exception.class,
                () -> likeService.likePost(1, 10)
        );

        assertEquals("You have already liked this post", ex.getMessage());
    }

    @Test
    void unlikePost_success() throws Exception {
        when(likeDao.isPostLikedByUser(10, 1)).thenReturn(true);

        likeService.unlikePost(1, 10);

        verify(likeDao).unlikePost(10, 1);
    }

    @Test
    void getLikeCount_success() throws Exception {
        when(likeDao.getLikeCount(10)).thenReturn(5);

        int count = likeService.getLikeCount(10);

        assertEquals(5, count);
    }

    @Test
    void getLikeCount_invalidPost() {
        Exception ex = assertThrows(
                Exception.class,
                () -> likeService.getLikeCount(0)
        );

        assertEquals("Invalid post", ex.getMessage());
    }
}