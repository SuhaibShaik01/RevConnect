package com.revconnect.dao;

import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BlockDao {

    private static final Logger logger =
            LogManager.getLogger(BlockDao.class);

    // Block a user
    public void blockUser(int blockerId, int blockedId) throws SQLException {

        String sql = """
                INSERT INTO blocked_users (blocker_id, blocked_id)
                VALUES (?, ?)
                """;

        logger.info("Blocking user: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);
            ps.executeUpdate();

            logger.info("User blocked successfully: blockerId={}, blockedId={}",
                    blockerId, blockedId);

        } catch (SQLException e) {
            logger.error("Error blocking user: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
    }

    // Unblock a user
    public int unblockUser(int blockerId, int blockedId) throws SQLException {

        String sql = """
                DELETE FROM blocked_users
                WHERE blocker_id = ? AND blocked_id = ?
                """;

        logger.info("Unblocking user: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("No block record found to remove: blockerId={}, blockedId={}",
                        blockerId, blockedId);
            } else {
                logger.info("User unblocked successfully: blockerId={}, blockedId={}",
                        blockerId, blockedId);
            }

        } catch (SQLException e) {
            logger.error("Error unblocking user: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
        return blockerId;
    }

    // Check if a user is blocked
    public boolean isBlocked(int blockerId, int blockedId) throws SQLException {

        String sql = """
                SELECT 1
                FROM blocked_users
                WHERE blocker_id = ? AND blocked_id = ?
                """;

        logger.info("Checking block status: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);

            ResultSet rs = ps.executeQuery();
            boolean blocked = rs.next();

            logger.info("Block status result: blockerId={}, blockedId={}, blocked={}",
                    blockerId, blockedId, blocked);

            return blocked;

        } catch (SQLException e) {
            logger.error("Error checking block status: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
    }

    // Remove block if exists (utility method like removeConnectionIfExists)
    public void removeBlockIfExists(int blockerId, int blockedId) throws SQLException {

        String sql = """
                DELETE FROM blocked_users
                WHERE blocker_id = ? AND blocked_id = ?
                """;

        logger.info("Removing block if exists: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);

            int rows = ps.executeUpdate();
            logger.info("removeBlockIfExists affected rows={}", rows);

        } catch (SQLException e) {
            logger.error("Error removing block if exists: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
    }
}
