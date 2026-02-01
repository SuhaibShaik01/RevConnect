package com.revconnect.service;

import com.revconnect.dao.FeedDao;
import com.revconnect.model.Post;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedServiceTest {

    @Mock
    private FeedDao feedDao;

    private FeedService feedService;

    @BeforeEach
    void setUp() {
        feedService = new FeedService(feedDao);
    }

    // ================= GET FEED =================

    @Test
    void getFeed_success() throws Exception {

        when(feedDao.getFeedPosts(1))
                .thenReturn(List.of(new Post(), new Post()));

        List<Post> posts = feedService.getFeed(1);

        assertEquals(2, posts.size());
        verify(feedDao).getFeedPosts(1);
    }

    @Test
    void getFeed_invalidUser() throws SQLException {

        Exception ex = assertThrows(
                Exception.class,
                () -> feedService.getFeed(0)
        );

        assertEquals("Invalid user", ex.getMessage());
        verify(feedDao, never()).getFeedPosts(anyInt());
    }

    // ================= HASHTAG SEARCH =================

    @Test
    void searchByHashtag_success() throws Exception {

        when(feedDao.searchPostsByHashtag("java", 1))
                .thenReturn(List.of(new Post()));

        List<Post> posts =
                feedService.searchByHashtag("java", 1);

        assertEquals(1, posts.size());
        verify(feedDao).searchPostsByHashtag("java", 1);
    }

    @Test
    void searchByHashtag_emptyHashtag() {

        Exception ex = assertThrows(
                Exception.class,
                () -> feedService.searchByHashtag("", 1)
        );

        assertEquals("Hashtag cannot be empty", ex.getMessage());
    }

    @Test
    void searchByHashtag_invalidUser() {

        Exception ex = assertThrows(
                Exception.class,
                () -> feedService.searchByHashtag("java", 0)
        );

        assertEquals("Invalid user", ex.getMessage());
    }

    // ================= TRENDING =================

    @Test
    void getTrendingHashtags_success() throws Exception {

        when(feedDao.getTrendingHashtags())
                .thenReturn(List.of("#java", "#spring"));

        List<String> trending =
                feedService.getTrendingHashtags();

        assertEquals(2, trending.size());
        verify(feedDao).getTrendingHashtags();
    }
}