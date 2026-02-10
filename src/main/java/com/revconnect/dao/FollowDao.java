package com.revconnect.dao;

import com.revconnect.model.Follow;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FollowDao {

    private static final Logger logger =
            LogManager.getLogger(FollowDao.class);

    // ================= CHECK FOLLOW STATUS =================
    public boolean isFollowing(int followerId, int followingId) throws SQLException {

        String sql = """
                SELECT follow_id
                FROM follows
                WHERE follower_id = ? AND following_id = ?
                """;

        logger.info("Checking follow status: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            logger.error("Error checking follow status", e);
            throw e;
        }
    }

    // ================= FOLLOW USER =================
    public void follow(int followerId, int followingId) throws SQLException {

        String sql = """
                INSERT INTO follows (follower_id, following_id)
                VALUES (?, ?)
                """;

        logger.info("Attempting follow: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error following user", e);
            throw e;
        }
    }

    // ================= UNFOLLOW USER =================
    public void unfollow(int followerId, int followingId) throws SQLException {

        String sql = """
                DELETE FROM follows
                WHERE follower_id = ? AND following_id = ?
                """;

        logger.info("Attempting unfollow: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error unfollowing user", e);
            throw e;
        }
    }

    // ================= GET FOLLOWERS =================
    public List<Follow> getFollowers(int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM follows
                WHERE following_id = ?
                """;

        List<Follow> followers = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followers.add(map(rs));
            }

        } catch (SQLException e) {
            logger.error("Error fetching followers", e);
            throw e;
        }

        return followers;
    }

    // ================= GET FOLLOWING =================
    public List<Follow> getFollowing(int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM follows
                WHERE follower_id = ?
                """;

        List<Follow> following = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                following.add(map(rs));
            }

        } catch (SQLException e) {
            logger.error("Error fetching following list", e);
            throw e;
        }

        return following;
    }

    // ================= REQUIRED FOR NEW POST NOTIFICATION =================
    public List<Integer> getFollowerIds(int userId) throws SQLException {

        String sql = """
                SELECT follower_id
                FROM follows
                WHERE following_id = ?
                """;

        List<Integer> followerIds = new ArrayList<>();

        logger.info("Fetching follower IDs for userId={}", userId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followerIds.add(rs.getInt("follower_id"));
            }

        } catch (SQLException e) {
            logger.error("Error fetching follower IDs", e);
            throw e;
        }

        return followerIds;
    }

    // ================= MAPPER =================
    private Follow map(ResultSet rs) throws SQLException {

        Follow f = new Follow();
        f.setFollowId(rs.getInt("follow_id"));
        f.setFollowerId(rs.getInt("follower_id"));
        f.setFollowingId(rs.getInt("following_id"));

        Timestamp ts = rs.getTimestamp("followed_at");
        if (ts != null) {
            f.setFollowedAt(ts.toLocalDateTime());
        }

        return f;
    }
}