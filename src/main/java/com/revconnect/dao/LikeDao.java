package com.revconnect.dao;

import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LikeDao {

    private static final Logger logger =
            LogManager.getLogger(LikeDao.class);

    public boolean isPostLikedByUser(int postId, int userId) throws SQLException {

        String sql = """
            SELECT 1
            FROM likes
            WHERE post_id = ? AND user_id = ?
            """;

        logger.info("Checking if post is liked: postId={}, userId={}", postId, userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();
            boolean liked = rs.next();

            logger.info("Like status checked: postId={}, userId={}, liked={}",
                    postId, userId, liked);

            return liked;

        } catch (SQLException e) {
            logger.error("Error checking like status: postId={}, userId={}",
                    postId, userId, e);
            throw e;
        }
    }

    public void likePost(int userId, int postId) throws SQLException {

        String sql = "INSERT INTO likes (post_id, user_id) VALUES (?, ?)";

        logger.info("Attempting to like post: postId={}, userId={}", postId, userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            ps.executeUpdate();

            logger.info("Post liked successfully: postId={}, userId={}", postId, userId);

        } catch (SQLException e) {
            logger.error("Error liking post: postId={}, userId={}",
                    postId, userId, e);
            throw e;
        }
    }

    public void unlikePost(int postId, int userId) throws SQLException {

        String sql = "DELETE FROM likes WHERE post_id = ? AND user_id = ?";

        logger.info("Attempting to unlike post: postId={}, userId={}", postId, userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("Unlike attempted but no like found: postId={}, userId={}",
                        postId, userId);
            } else {
                logger.info("Post unliked successfully: postId={}, userId={}",
                        postId, userId);
            }

        } catch (SQLException e) {
            logger.error("Error unliking post: postId={}, userId={}",
                    postId, userId, e);
            throw e;
        }
    }

    public int getLikeCount(int postId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM likes WHERE post_id = ?";

        logger.info("Fetching like count for postId={}", postId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                logger.info("Like count fetched: postId={}, count={}", postId, count);
                return count;
            }

        } catch (SQLException e) {
            logger.error("Error fetching like count for postId={}", postId, e);
            throw e;
        }

        return 0;
    }
}