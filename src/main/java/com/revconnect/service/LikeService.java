package com.revconnect.service;

import com.revconnect.dao.LikeDao;
import com.revconnect.dao.PostDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LikeService {

    private static final Logger logger =
            LogManager.getLogger(LikeService.class);

    private final LikeDao likeDao;
    private final PostDao postDao;
    private final BlockService blockService;
    private final NotificationService notificationService;

    // ✅ DEFAULT constructor (for application)
    public LikeService() {
        this(
                new LikeDao(),
                new PostDao(),
                new BlockService(),
                new NotificationService()
        );
    }

    // ✅ TEST constructor (for Mockito)
    public LikeService(
            LikeDao likeDao,
            PostDao postDao,
            BlockService blockService,
            NotificationService notificationService
    ) {
        this.likeDao = likeDao;
        this.postDao = postDao;
        this.blockService = blockService;
        this.notificationService = notificationService;
    }

    public void likePost(int userId, int postId) throws Exception {

        if (userId <= 0 || postId <= 0) {
            throw new Exception("Invalid input");
        }

        int postOwnerId = postDao.getPostOwner(postId);
        if (postOwnerId <= 0) {
            throw new Exception("Post not found");
        }

        if (likeDao.isPostLikedByUser(postId, userId)) {
            throw new Exception("You have already liked this post");
        }

        // 1. Like the post
        likeDao.likePost(userId, postId);

        // 2. 🔔 SEND NOTIFICATION (FIX)
        if (userId != postOwnerId) {
            notificationService.notifyUser(
                    postOwnerId,
                    "LIKE",
                    "Your post was liked"
            );
        }
    }

    public void unlikePost(int userId, int postId) throws Exception {

        if (userId <= 0 || postId <= 0) {
            throw new Exception("Invalid post or user");
        }

        if (!likeDao.isPostLikedByUser(postId, userId)) {
            throw new Exception("You have not liked this post");
        }

        likeDao.unlikePost(postId, userId);
    }

    public int getLikeCount(int postId) throws Exception {

        if (postId <= 0) {
            throw new Exception("Invalid post");
        }

        return likeDao.getLikeCount(postId);
    }
}