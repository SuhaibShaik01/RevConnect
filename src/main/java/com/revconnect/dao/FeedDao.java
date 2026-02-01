package com.revconnect.dao;

import com.revconnect.model.Post;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedDao {

    private static final Logger logger =
            LogManager.getLogger(FeedDao.class);

    // ================= FEED =================
    public List<Post> getFeedPosts(int viewerUserId) throws SQLException {

        String sql = """
            SELECT p.*
            FROM posts p
            JOIN users u ON p.user_id = u.user_id
            WHERE
                NOT EXISTS (
                    SELECT 1
                    FROM blocked_users b
                    WHERE
                        (b.blocker_id = ? AND b.blocked_id = u.user_id)
                        OR
                        (b.blocker_id = u.user_id AND b.blocked_id = ?)
                )
                AND (
                    u.user_id = ?
                    OR u.is_private = 'N'
                    OR (
                        u.is_private = 'Y'
                        AND EXISTS (
                            SELECT 1
                            FROM connections c
                            WHERE c.status = 'ACCEPTED'
                            AND (
                                (c.sender_id = ? AND c.receiver_id = u.user_id)
                                OR
                                (c.receiver_id = ? AND c.sender_id = u.user_id)
                            )
                        )
                    )
                )
            ORDER BY p.created_at DESC
        """;

        logger.info("Fetching feed for viewerUserId={}", viewerUserId);

        List<Post> posts = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, viewerUserId);
            ps.setInt(2, viewerUserId);
            ps.setInt(3, viewerUserId);
            ps.setInt(4, viewerUserId);
            ps.setInt(5, viewerUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                posts.add(mapPost(rs));
            }

            if (posts.isEmpty()) {
                logger.warn("Feed is empty for viewerUserId={}", viewerUserId);
            } else {
                logger.info("Feed fetched successfully: viewerUserId={}, postCount={}",
                        viewerUserId, posts.size());
            }

        } catch (SQLException e) {
            logger.error("Error fetching feed for viewerUserId={}", viewerUserId, e);
            throw e;
        }

        return posts;
    }

    // ================= HASHTAG SEARCH =================
    public List<Post> searchPostsByHashtag(String hashtag, int viewerUserId)
            throws SQLException {

        String sql = """
            SELECT p.*
            FROM posts p
            JOIN users u ON p.user_id = u.user_id
            WHERE LOWER(p.hashtags) LIKE ?
              AND NOT EXISTS (
                    SELECT 1
                    FROM blocked_users b
                    WHERE
                        (b.blocker_id = ? AND b.blocked_id = u.user_id)
                        OR
                        (b.blocker_id = u.user_id AND b.blocked_id = ?)
              )
            ORDER BY p.created_at DESC
        """;

        logger.info("Searching posts by hashtag='{}' for viewerUserId={}",
                hashtag, viewerUserId);

        List<Post> posts = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + hashtag.toLowerCase() + "%");
            ps.setInt(2, viewerUserId);
            ps.setInt(3, viewerUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                posts.add(mapPost(rs));
            }

            if (posts.isEmpty()) {
                logger.warn("No posts found for hashtag='{}', viewerUserId={}",
                        hashtag, viewerUserId);
            } else {
                logger.info("Hashtag search success: hashtag='{}', resultCount={}",
                        hashtag, posts.size());
            }

        } catch (SQLException e) {
            logger.error("Error searching posts by hashtag='{}' for viewerUserId={}",
                    hashtag, viewerUserId, e);
            throw e;
        }

        return posts;
    }

    // ================= TRENDING =================
    public List<String> getTrendingHashtags() throws SQLException {

        String sql = """
            SELECT hashtags, COUNT(*) AS cnt
            FROM posts
            WHERE hashtags IS NOT NULL
            GROUP BY hashtags
            ORDER BY cnt DESC
            FETCH FIRST 5 ROWS ONLY
        """;

        logger.info("Fetching trending hashtags");

        List<String> trending = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                trending.add(rs.getString("hashtags"));
            }

            logger.info("Trending hashtags fetched, count={}", trending.size());

        } catch (SQLException e) {
            logger.error("Error fetching trending hashtags", e);
            throw e;
        }

        return trending;
    }

    // ================= MAPPER =================
    private Post mapPost(ResultSet rs) throws SQLException {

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

        return post;
    }
}