package com.revconnect.service;

import com.revconnect.dao.PostDao;
import com.revconnect.model.Post;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostDao postDao;

    @InjectMocks
    private PostService postService;

    @Test
    void createPost_success() throws Exception {
        Post post = new Post();
        post.setUserId(1);
        post.setContent("Hello world");

        postService.createPost(post);

        verify(postDao).createPost(post);
    }

    @Test
    void createPost_emptyContent() {
        Post post = new Post();
        post.setUserId(1);
        post.setContent("");

        Exception ex = assertThrows(
                Exception.class,
                () -> postService.createPost(post)
        );

        assertEquals("Post content cannot be empty", ex.getMessage());
    }

    @Test
    void getMyPosts_success() throws Exception {
        when(postDao.getPostsByUserId(1)).thenReturn(List.of());

        List<Post> posts = postService.getMyPosts(1);

        assertNotNull(posts);
        verify(postDao).getPostsByUserId(1);
    }

    @Test
    void updatePost_success() throws Exception {
        Post post = new Post();
        post.setPostId(10);
        post.setUserId(1);
        post.setContent("Updated");

        postService.updatePost(post);

        verify(postDao).updatePost(post);
    }

    @Test
    void deletePost_success() throws Exception {
        postService.deletePost(10, 1);

        verify(postDao).deletePost(10, 1);
    }
}