package com.revconnect.service;

import com.revconnect.dao.FollowDao;
import com.revconnect.dao.UserDao;
import com.revconnect.model.Follow;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class FollowService {

    private static final Logger logger =
            LogManager.getLogger(FollowService.class);

    private final FollowDao followDao;
    private final UserDao userDao;
    private final BlockService blockService;
    private final NotificationService notificationService;

    // ✅ DEFAULT constructor (for application)
    public FollowService() {
        this(
                new FollowDao(),
                new UserDao(),
                new BlockService(),
                new NotificationService()
        );
    }

    // ✅ TEST constructor (for Mockito)
    public FollowService(
            FollowDao followDao,
            UserDao userDao,
            BlockService blockService,
            NotificationService notificationService
    ) {
        this.followDao = followDao;
        this.userDao = userDao;
        this.blockService = blockService;
        this.notificationService = notificationService;
    }

    public void followUser(int followerId, int followingId) throws Exception {

        logger.info("Follow attempt: followerId={}, followingId={}",
                followerId, followingId);

        if (followerId <= 0 || followingId <= 0) {
            throw new Exception("Invalid user");
        }

        if (followerId == followingId) {
            throw new Exception("You cannot follow yourself");
        }

        if (userDao.getUserById(followingId) == null) {
            throw new Exception("User not found");
        }

        if (blockService.isBlocked(followerId, followingId)
                || blockService.isBlocked(followingId, followerId)) {
            throw new Exception("You cannot follow this user");
        }

        if (followDao.isFollowing(followerId, followingId)) {
            throw new Exception("Already following this user");
        }

        followDao.follow(followerId, followingId);

        notificationService.notifyUser(
                followingId,
                "FOLLOW",
                "You have a new follower"
        );
    }

    public void unfollowUser(int followerId, int followingId) throws Exception {

        if (followerId <= 0 || followingId <= 0) {
            throw new Exception("Invalid user");
        }

        if (!followDao.isFollowing(followerId, followingId)) {
            throw new Exception("You are not following this user");
        }

        followDao.unfollow(followerId, followingId);
    }

    public List<Follow> getFollowers(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return followDao.getFollowers(userId);
    }

    public List<Follow> getFollowing(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return followDao.getFollowing(userId);
    }
}