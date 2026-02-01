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

        logger.info("Attempting to block user: blockerId={}, blockedId={}",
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

        logger.info("Attempting to unblock user: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("User unblocked successfully: blockerId={}, blockedId={}",
                        blockerId, blockedId);
            } else {
                logger.warn("Unblock attempted but no record found: blockerId={}, blockedId={}",
                        blockerId, blockedId);
            }

            return rows;

        } catch (SQLException e) {
            logger.error("Error unblocking user: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
    }

    // Check if blocked
    public boolean isBlocked(int blockerId, int blockedId) throws SQLException {

        String sql = """
            SELECT 1
            FROM blocked_users
            WHERE blocker_id = ? AND blocked_id = ?
            """;

        logger.debug("Checking block status: blockerId={}, blockedId={}",
                blockerId, blockedId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, blockerId);
            ps.setInt(2, blockedId);

            ResultSet rs = ps.executeQuery();
            boolean blocked = rs.next();

            logger.info("Block status checked: blockerId={}, blockedId={}, isBlocked={}",
                    blockerId, blockedId, blocked);

            return blocked;

        } catch (SQLException e) {
            logger.error("Error checking block status: blockerId={}, blockedId={}",
                    blockerId, blockedId, e);
            throw e;
        }
    }
}
