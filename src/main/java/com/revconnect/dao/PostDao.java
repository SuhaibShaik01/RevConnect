package com.revconnect.dao;

import com.revconnect.model.Post;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PostDao {

    private static final Logger logger =
            LogManager.getLogger(PostDao.class);

    public void createPost(Post post) throws SQLException {

        String sql = """
                INSERT INTO posts (user_id, content, hashtags, is_pinned, post_type)
                VALUES (?, ?, ?, ?, ?)
                """;

        logger.info("Creating post: userId={}, pinned={}",
                post.getUserId(), post.isPinned());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, post.getUserId());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getHashtags());
            ps.setString(4, post.isPinned() ? "Y" : "N");
            ps.setString(5, post.getPostType());

            ps.executeUpdate();

            logger.info("Post created successfully for userId={}",
                    post.getUserId());

        } catch (SQLException e) {
            logger.error("Error creating post for userId={}",
                    post.getUserId(), e);
            throw e;
        }
    }

    public List<Post> getPostsByUserId(int userId) throws SQLException {

        String sql = """
                SELECT * FROM posts
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        logger.info("Fetching posts for userId={}", userId);

        List<Post> posts = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Post post = new Post();
                post.setPostId(rs.getInt("post_id"));
                post.setUserId(rs.getInt("user_id"));
                post.setContent(rs.getString("content"));
                post.setHashtags(rs.getString("hashtags"));
                post.setPinned("Y".equals(rs.getString("is_pinned")));

                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    post.setCreatedAt(ts.toLocalDateTime());
                }

                posts.add(post);
            }

            if (posts.isEmpty()) {
                logger.warn("No posts found for userId={}", userId);
            } else {
                logger.info("Posts fetched: userId={}, count={}",
                        userId, posts.size());
            }

        } catch (SQLException e) {
            logger.error("Error fetching posts for userId={}", userId, e);
            throw e;
        }

        return posts;
    }

    public void updatePost(Post post) throws SQLException {

        String sql = """
                UPDATE posts
                SET content = ?, hashtags = ?
                WHERE post_id = ? AND user_id = ?
                """;

        logger.info("Updating post: postId={}, userId={}",
                post.getPostId(), post.getUserId());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, post.getContent());
            ps.setString(2, post.getHashtags());
            ps.setInt(3, post.getPostId());
            ps.setInt(4, post.getUserId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("Post update failed or not authorized: postId={}, userId={}",
                        post.getPostId(), post.getUserId());
            } else {
                logger.info("Post updated successfully: postId={}",
                        post.getPostId());
            }

        } catch (SQLException e) {
            logger.error("Error updating post: postId={}, userId={}",
                    post.getPostId(), post.getUserId(), e);
            throw e;
        }
    }

    public void deletePost(int postId, int userId) throws SQLException {

        String sql = "DELETE FROM posts WHERE post_id = ? AND user_id = ?";

        logger.info("Deleting post: postId={}, userId={}", postId, userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("Post delete failed or not authorized: postId={}, userId={}",
                        postId, userId);
            } else {
                logger.info("Post deleted successfully: postId={}", postId);
            }

        } catch (SQLException e) {
            logger.error("Error deleting post: postId={}, userId={}",
                    postId, userId, e);
            throw e;
        }
    }

    public int getPostOwner(int postId) throws SQLException {

        String sql = "SELECT user_id FROM posts WHERE post_id = ?";

        logger.info("Fetching post owner: postId={}", postId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int ownerId = rs.getInt("user_id");
                logger.info("Post owner found: postId={}, ownerId={}",
                        postId, ownerId);
                return ownerId;
            }

            logger.warn("Post owner not found: postId={}", postId);

        } catch (SQLException e) {
            logger.error("Error fetching post owner: postId={}", postId, e);
            throw e;
        }

        return -1;
    }

    public void sharePost(int userId, int originalPostId, int originalUserId)
            throws SQLException {

        String sql = """
        INSERT INTO posts
        (user_id, content, hashtags, is_pinned, original_post_id, original_user_id)
        SELECT ?, content, hashtags, 'N', ?, ?
        FROM posts
        WHERE post_id = ?
    """;

        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, originalPostId);
            ps.setInt(3, originalUserId);
            ps.setInt(4, originalPostId);

            ps.executeUpdate();
        }
    }

    public int getCommentCount(int postId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM comments WHERE post_id = ?";

        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getShareCount(int postId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM posts WHERE original_post_id = ?";

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void unpinAllPosts(int userId) throws SQLException {
        String sql = "UPDATE posts SET is_pinned = 'N' WHERE user_id = ?";
        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void pinPost(int postId, int userId) throws SQLException {
        String sql = """
        UPDATE posts
        SET is_pinned = 'Y'
        WHERE post_id = ? AND user_id = ?
    """;

        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}