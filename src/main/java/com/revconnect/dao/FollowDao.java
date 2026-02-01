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

    public boolean isFollowing(int followerId, int followingId) throws SQLException {

        String sql = """
                SELECT follow_id FROM follows
                WHERE follower_id = ? AND following_id = ?
                """;

        logger.info("Checking follow status: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            ResultSet rs = ps.executeQuery();
            boolean following = rs.next();

            logger.info("Follow status checked: followerId={}, followingId={}, isFollowing={}",
                    followerId, followingId, following);

            return following;

        } catch (SQLException e) {
            logger.error("Error checking follow status: followerId={}, followingId={}",
                    followerId, followingId, e);
            throw e;
        }
    }

    public void follow(int followerId, int followingId) throws SQLException {

        String sql = """
                INSERT INTO follows (follower_id, following_id)
                VALUES (?, ?)
                """;

        logger.info("Attempting to follow: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            ps.executeUpdate();

            logger.info("Follow successful: followerId={}, followingId={}",
                    followerId, followingId);

        } catch (SQLException e) {
            logger.error("Error following user: followerId={}, followingId={}",
                    followerId, followingId, e);
            throw e;
        }
    }

    public void unfollow(int followerId, int followingId) throws SQLException {

        String sql = """
                DELETE FROM follows
                WHERE follower_id = ? AND following_id = ?
                """;

        logger.info("Attempting to unfollow: followerId={}, followingId={}",
                followerId, followingId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("Unfollow attempted but no record found: followerId={}, followingId={}",
                        followerId, followingId);
            } else {
                logger.info("Unfollow successful: followerId={}, followingId={}",
                        followerId, followingId);
            }

        } catch (SQLException e) {
            logger.error("Error unfollowing user: followerId={}, followingId={}",
                    followerId, followingId, e);
            throw e;
        }
    }

    public List<Follow> getFollowers(int userId) throws SQLException {

        String sql = """
                SELECT * FROM follows
                WHERE following_id = ?
                """;

        logger.info("Fetching followers for userId={}", userId);

        List<Follow> followers = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                followers.add(map(rs));
            }

            if (followers.isEmpty()) {
                logger.warn("No followers found for userId={}", userId);
            } else {
                logger.info("Followers fetched: userId={}, count={}",
                        userId, followers.size());
            }

        } catch (SQLException e) {
            logger.error("Error fetching followers for userId={}", userId, e);
            throw e;
        }

        return followers;
    }

    public List<Follow> getFollowing(int userId) throws SQLException {

        String sql = """
                SELECT * FROM follows
                WHERE follower_id = ?
                """;

        logger.info("Fetching following list for userId={}", userId);

        List<Follow> following = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                following.add(map(rs));
            }

            if (following.isEmpty()) {
                logger.warn("User is not following anyone: userId={}", userId);
            } else {
                logger.info("Following list fetched: userId={}, count={}",
                        userId, following.size());
            }

        } catch (SQLException e) {
            logger.error("Error fetching following list for userId={}", userId, e);
            throw e;
        }

        return following;
    }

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