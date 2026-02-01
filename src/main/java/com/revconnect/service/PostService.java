package com.revconnect.service;

import com.revconnect.dao.PostDao;
import com.revconnect.model.Post;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class PostService {

    private static final Logger logger =
            LogManager.getLogger(PostService.class);

    private final PostDao postDao;

    // ✅ DEFAULT constructor (for application)
    public PostService() {
        this(new PostDao());
    }

    // ✅ TEST constructor (for Mockito)
    public PostService(PostDao postDao) {
        this.postDao = postDao;
    }

    // ================= CREATE POST =================
    public void createPost(Post post) throws Exception {

        if (post == null) {
            throw new Exception("Post data is required");
        }

        if (post.getUserId() <= 0) {
            throw new Exception("Invalid user");
        }

        if (post.getContent() == null || post.getContent().isBlank()) {
            throw new Exception("Post content cannot be empty");
        }

        postDao.createPost(post);
    }

    // ================= VIEW MY POSTS =================
    public List<Post> getMyPosts(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return postDao.getPostsByUserId(userId);
    }

    // ================= UPDATE POST =================
    public void updatePost(Post post) throws Exception {

        if (post == null) {
            throw new Exception("Post data is required");
        }

        if (post.getPostId() <= 0 || post.getUserId() <= 0) {
            throw new Exception("Invalid post or user");
        }

        if (post.getContent() == null || post.getContent().isBlank()) {
            throw new Exception("Post content cannot be empty");
        }

        postDao.updatePost(post);
    }

    // ================= DELETE POST =================
    public void deletePost(int postId, int userId) throws Exception {

        if (postId <= 0 || userId <= 0) {
            throw new Exception("Invalid post or user");
        }

        postDao.deletePost(postId, userId);
    }
}