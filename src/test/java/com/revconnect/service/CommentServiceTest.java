package com.revconnect.service;

import com.revconnect.dao.CommentDao;
import com.revconnect.dao.PostDao;
import com.revconnect.model.Comment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentDao commentDao;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PostDao postDao;

    @Mock
    private BlockService blockService;

    private CommentService commentService;

    @BeforeEach
    void setUp() {
        commentService = new CommentService(
                commentDao,
                notificationService,
                postDao,
                blockService
        );
    }

    // ================= ADD COMMENT =================

    @Test
    void addComment_success() throws Exception {

        when(postDao.getPostOwner(10)).thenReturn(2);
        when(blockService.isBlocked(1, 2)).thenReturn(false);
        when(blockService.isBlocked(2, 1)).thenReturn(false);

        commentService.addComment(1, 10, "Nice post!");

        verify(commentDao).addComment(1, 10, "Nice post!");
    }

    @Test
    void addComment_emptyContent() {

        Exception ex = assertThrows(Exception.class, () ->
                commentService.addComment(1, 10, "")
        );

        assertEquals("Comment cannot be empty", ex.getMessage());
        verifyNoInteractions(commentDao);
    }

    @Test
    void addComment_postNotFound() throws Exception {

        when(postDao.getPostOwner(10)).thenReturn(-1);

        Exception ex = assertThrows(Exception.class, () ->
                commentService.addComment(1, 10, "Hello")
        );

        assertEquals("Post not found", ex.getMessage());
    }

    @Test
    void addComment_blockedUser() throws Exception {

        when(postDao.getPostOwner(10)).thenReturn(2);
        when(blockService.isBlocked(1, 2)).thenReturn(true);

        Exception ex = assertThrows(Exception.class, () ->
                commentService.addComment(1, 10, "Blocked")
        );

        assertEquals("You cannot comment on this post", ex.getMessage());
    }

    // ================= GET COMMENTS =================

    @Test
    void getComments_success() throws Exception {

        when(commentDao.getCommentsByPostId(10))
                .thenReturn(List.of(new Comment(), new Comment()));

        List<Comment> result = commentService.getCommentsByPost(10);

        assertEquals(2, result.size());
    }

    @Test
    void getComments_invalidPost() {

        Exception ex = assertThrows(Exception.class, () ->
                commentService.getCommentsByPost(0)
        );

        assertEquals("Invalid post", ex.getMessage());
    }

    // ================= DELETE COMMENT =================

    @Test
    void deleteComment_success() throws Exception {

        commentService.deleteComment(5, 1);

        verify(commentDao).deleteComment(5, 1);
    }

    @Test
    void deleteComment_invalidInput() {

        Exception ex = assertThrows(Exception.class, () ->
                commentService.deleteComment(0, 1)
        );

        assertEquals("Invalid comment or user", ex.getMessage());
    }
}