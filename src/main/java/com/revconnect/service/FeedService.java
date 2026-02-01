package com.revconnect.service;

import com.revconnect.dao.FeedDao;
import com.revconnect.model.Post;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class FeedService {

    private static final Logger logger =
            LogManager.getLogger(FeedService.class);

    private final FeedDao feedDao;

    // ✅ Constructor injection (REQUIRED for Mockito)
    public FeedService(FeedDao feedDao) {
        this.feedDao = feedDao;
    }

    // ================= FEED =================
    public List<Post> getFeed(int userId) throws Exception {

        logger.info("Fetch feed attempt for userId={}", userId);

        if (userId <= 0) {
            logger.warn("Fetch feed failed: invalid userId={}", userId);
            throw new Exception("Invalid user");
        }

        List<Post> posts = feedDao.getFeedPosts(userId);

        logger.info("Feed fetched successfully: {} post(s) for userId={}",
                posts.size(), userId);

        return posts;
    }

    // ================= HASHTAG SEARCH =================
    public List<Post> searchByHashtag(String hashtag, int viewerUserId)
            throws Exception {

        logger.info("Hashtag search attempt: hashtag='{}', viewerUserId={}",
                hashtag, viewerUserId);

        if (viewerUserId <= 0) {
            logger.warn("Hashtag search failed: invalid viewerUserId={}",
                    viewerUserId);
            throw new Exception("Invalid user");
        }

        if (hashtag == null || hashtag.isBlank()) {
            logger.warn("Hashtag search failed: empty hashtag");
            throw new Exception("Hashtag cannot be empty");
        }

        List<Post> posts =
                feedDao.searchPostsByHashtag(hashtag, viewerUserId);

        logger.info("Hashtag search completed: {} post(s) found for hashtag='{}'",
                posts.size(), hashtag);

        return posts;
    }

    // ================= TRENDING =================
    public List<String> getTrendingHashtags() throws Exception {

        logger.info("Fetching trending hashtags");

        List<String> trending = feedDao.getTrendingHashtags();

        logger.info("Fetched {} trending hashtag(s)", trending.size());

        return trending;
    }
}