package com.revconnect.service;

import com.revconnect.dao.CommentDao;
import com.revconnect.dao.PostDao;
import com.revconnect.model.Comment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class CommentService {

    private static final Logger logger =
            LogManager.getLogger(CommentService.class);

    private final CommentDao commentDao;
    private final NotificationService notificationService;
    private final PostDao postDao;
    private final BlockService blockService;

    // ✅ Constructor Injection (REQUIRED for Mockito)
    public CommentService(
            CommentDao commentDao,
            NotificationService notificationService,
            PostDao postDao,
            BlockService blockService
    ) {
        this.commentDao = commentDao;
        this.notificationService = notificationService;
        this.postDao = postDao;
        this.blockService = blockService;
    }

    // ================= ADD COMMENT =================
    public void addComment(int userId, int postId, String text) throws Exception {

        if (userId <= 0 || postId <= 0) {
            throw new Exception("Invalid input");
        }

        if (text == null || text.isBlank()) {
            throw new Exception("Comment cannot be empty");
        }

        // 1. SAVE COMMENT
        commentDao.addComment(userId, postId, text);

        // 2. FIND POST OWNER
        int postOwnerId = postDao.getPostOwner(postId);

        if (postOwnerId <= 0) {
            return; // safety
        }

        // 3. 🔔 SEND NOTIFICATION (IMPORTANT)
        if (userId != postOwnerId) {
            notificationService.notifyUser(
                    postOwnerId,
                    "COMMENT",
                    "Someone commented on your post"
            );
        }
    }

    // ================= GET COMMENTS =================
    public List<Comment> getCommentsByPost(int postId) throws Exception {

        logger.info("Fetching comments for postId={}", postId);

        if (postId <= 0) {
            logger.warn("Fetch comments failed: invalid postId={}", postId);
            throw new Exception("Invalid post");
        }

        List<Comment> comments =
                commentDao.getCommentsByPostId(postId);

        logger.info("Fetched {} comment(s) for postId={}",
                comments.size(), postId);

        return comments;
    }

    // ================= DELETE COMMENT =================
    public void deleteComment(int commentId, int userId)
            throws Exception {

        logger.info("Delete comment attempt: commentId={}, userId={}",
                commentId, userId);

        if (commentId <= 0 || userId <= 0) {
            logger.warn(
                    "Delete comment failed: invalid input (commentId={}, userId={})",
                    commentId, userId
            );
            throw new Exception("Invalid comment or user");
        }

        commentDao.deleteComment(commentId, userId);

        logger.info("Comment deleted successfully: commentId={}, userId={}",
                commentId, userId);
    }

    public void replyToComment(int userId,
                               int postId,
                               int parentCommentId,
                               String content) throws Exception {

        if (content == null || content.isBlank())
            throw new Exception("Reply cannot be empty");

        int postOwnerId = postDao.getPostOwner(postId);

        // ✅ ONLY post owner (business/creator) can reply
        if (postOwnerId != userId)
            throw new Exception("You can reply only to comments on your post");

        commentDao.replyToComment(userId, postId, parentCommentId, content);
    }
}