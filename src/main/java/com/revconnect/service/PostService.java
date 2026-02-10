package com.revconnect.service;

import com.revconnect.dao.CommentDao;
import com.revconnect.dao.LikeDao;
import com.revconnect.dao.PostDao;
import com.revconnect.dao.FollowDao;
import com.revconnect.model.Post;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class PostService {

    private static final Logger logger =
            LogManager.getLogger(PostService.class);

    private final PostDao postDao;
    private final LikeDao likeDao;
    private final CommentDao commentDao;
    private final NotificationService notificationService;
    private final FollowDao followDao;

    // ✅ DEFAULT constructor (APPLICATION)
    public PostService() {
        this.postDao = new PostDao();
        this.likeDao = new LikeDao();
        this.commentDao = new CommentDao();
        this.notificationService = new NotificationService();
        this.followDao = new FollowDao();
    }

    // ✅ TEST constructor (JUnit / Mockito)
    public PostService(PostDao postDao,
                       LikeDao likeDao,
                       CommentDao commentDao,
                       NotificationService notificationService,
                       FollowDao followDao) {

        this.postDao = postDao;
        this.likeDao = likeDao;
        this.commentDao = commentDao;
        this.notificationService = notificationService;
        this.followDao = followDao;
    }

    // ================= CREATE POST =================
    public void createPost(Post post) throws Exception {

        if (post == null)
            throw new Exception("Post data required");

        if (post.getUserId() <= 0)
            throw new Exception("Invalid user");

        if (post.getContent() == null || post.getContent().isBlank())
            throw new Exception("Post content cannot be empty");

        // default post type
        if (post.getPostType() == null) {
            post.setPostType("NORMAL");
        }

        // 1️⃣ create post
        postDao.createPost(post);

        // 2️⃣ notify followers ONLY for CREATOR / BUSINESS posts
        if (!"NORMAL".equalsIgnoreCase(post.getPostType())) {

            List<Integer> followerIds =
                    followDao.getFollowerIds(post.getUserId());

            for (int followerId : followerIds) {
                notificationService.notifyUser(
                        followerId,
                        "NEW_POST",
                        "New post from an account you follow"
                );
            }
        }
    }

    // ================= VIEW MY POSTS =================
    public List<Post> getMyPosts(int userId) throws Exception {

        if (userId <= 0)
            throw new Exception("Invalid user");

        return postDao.getPostsByUserId(userId);
    }

    // ================= UPDATE POST =================
    public void updatePost(Post post) throws Exception {

        if (post == null)
            throw new Exception("Post data is required");

        if (post.getPostId() <= 0 || post.getUserId() <= 0)
            throw new Exception("Invalid post or user");

        if (post.getContent() == null || post.getContent().isBlank())
            throw new Exception("Post content cannot be empty");

        postDao.updatePost(post);
    }

    // ================= DELETE POST =================
    public void deletePost(int postId, int userId) throws Exception {

        if (postId <= 0 || userId <= 0)
            throw new Exception("Invalid post or user");

        postDao.deletePost(postId, userId);
    }

    // ================= SHARE POST =================
    public void sharePost(int userId, int postId) throws Exception {

        if (userId <= 0 || postId <= 0)
            throw new Exception("Invalid input");

        int originalOwnerId = postDao.getPostOwner(postId);
        if (originalOwnerId <= 0)
            throw new Exception("Original post not found");

        postDao.sharePost(userId, postId, originalOwnerId);

        // 🔔 Notification
        if (userId != originalOwnerId) {
            notificationService.notifyUser(
                    originalOwnerId,
                    "SHARE",
                    "Your post was shared"
            );
        }
    }

    // ================= POST ANALYTICS =================
    public void viewPostAnalytics(int postId) throws Exception {

        if (postId <= 0)
            throw new Exception("Invalid post");

        int likes = likeDao.getLikeCount(postId);
        int comments = commentDao.getCommentCount(postId);
        int shares = postDao.getShareCount(postId);

        System.out.println("\n--- Post Analytics ---");
        System.out.println("Total Likes   : " + likes);
        System.out.println("Total Comments: " + comments);
        System.out.println("Total Shares  : " + shares);
    }

    public void pinPost(int userId, int postId) throws Exception {

        if (userId <= 0 || postId <= 0)
            throw new Exception("Invalid input");

        int ownerId = postDao.getPostOwner(postId);
        if (ownerId != userId)
            throw new Exception("You can pin only your own post");

        // 1️⃣ Unpin previous posts
        postDao.unpinAllPosts(userId);

        // 2️⃣ Pin selected post
        postDao.pinPost(postId, userId);
    }


}