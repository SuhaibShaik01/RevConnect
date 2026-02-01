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
    public void addComment(int userId, int postId, String content)
            throws Exception {

        logger.info("Add comment attempt: userId={}, postId={}",
                userId, postId);

        if (content == null || content.isBlank()) {
            logger.warn("Add comment failed: empty content (userId={}, postId={})",
                    userId, postId);
            throw new Exception("Comment cannot be empty");
        }

        int postOwnerId = postDao.getPostOwner(postId);

        if (postOwnerId == -1) {
            logger.warn("Add comment failed: post not found (postId={})",
                    postId);
            throw new Exception("Post not found");
        }

        // 🚫 BLOCK CHECK (both directions)
        if (blockService.isBlocked(userId, postOwnerId)
                || blockService.isBlocked(postOwnerId, userId)) {

            logger.warn("Add comment blocked: userId={} ↔ postOwnerId={}",
                    userId, postOwnerId);
            throw new Exception("You cannot comment on this post");
        }

        commentDao.addComment(userId, postId, content);

        logger.info("Comment added successfully: userId={}, postId={}",
                userId, postId);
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
}