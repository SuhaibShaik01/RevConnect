package com.revconnect.dao;

import com.revconnect.model.Comment;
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

public class CommentDao {

    private static final Logger logger =
            LogManager.getLogger(CommentDao.class);

    public void addComment(int userId, int postId, String content)
            throws SQLException {

        String sql = """
            INSERT INTO comments (user_id, post_id, comment_text)
            VALUES (?, ?, ?)
            """;

        logger.info("Adding comment by userId={} on postId={}", userId, postId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, postId);
            ps.setString(3, content);

            ps.executeUpdate();

            logger.info("Comment added successfully by userId={} on postId={}",
                    userId, postId);

        } catch (SQLException e) {
            logger.error("Error adding comment by userId={} on postId={}",
                    userId, postId, e);
            throw e;
        }
    }

    public List<Comment> getCommentsByPostId(int postId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM comments
                WHERE post_id = ?
                ORDER BY commented_at ASC
                """;

        logger.info("Fetching comments for postId={}", postId);

        List<Comment> comments = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Comment comment = new Comment();
                comment.setCommentId(rs.getInt("comment_id"));
                comment.setPostId(rs.getInt("post_id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setCommentText(rs.getString("comment_text"));

                Timestamp ts = rs.getTimestamp("commented_at");
                if (ts != null) {
                    comment.setCommentedAt(ts.toLocalDateTime());
                }

                comments.add(comment);
            }

            logger.info("Fetched {} comment(s) for postId={}",
                    comments.size(), postId);

            return comments;

        } catch (SQLException e) {
            logger.error("Error fetching comments for postId={}", postId, e);
            throw e;
        }
    }

    public void deleteComment(int commentId, int userId)
            throws SQLException {

        String sql =
                "DELETE FROM comments WHERE comment_id = ? AND user_id = ?";

        logger.info("Deleting commentId={} by userId={}", commentId, userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn(
                        "No comment deleted (not found or unauthorized). commentId={}, userId={}",
                        commentId, userId
                );
            } else {
                logger.info(
                        "Comment deleted successfully. commentId={}, userId={}",
                        commentId, userId
                );
            }

        } catch (SQLException e) {
            logger.error(
                    "Error deleting commentId={} by userId={}",
                    commentId, userId, e
            );
            throw e;
        }
    }

    public int getCommentCount(int postId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM comments WHERE post_id = ?";

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void replyToComment(int userId,
                               int postId,
                               int parentCommentId,
                               String content) throws SQLException {

        String sql = """
        INSERT INTO comments (user_id, post_id, comment_text, parent_comment_id)
        VALUES (?, ?, ?, ?)
    """;

        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, postId);
            ps.setString(3, content);
            ps.setInt(4, parentCommentId);

            ps.executeUpdate();
        }
    }
}