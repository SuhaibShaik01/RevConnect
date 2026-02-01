package com.revconnect.dao;

import com.revconnect.model.Connection;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ConnectionDao {

    private static final Logger logger =
            LogManager.getLogger(ConnectionDao.class);

    public void sendConnectionRequest(int senderId, int receiverId) throws SQLException {

        String sql = """
                INSERT INTO connections (sender_id, receiver_id, status)
                VALUES (?, ?, 'PENDING')
                """;

        logger.info("Sending connection request: senderId={}, receiverId={}",
                senderId, receiverId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.executeUpdate();

            logger.info("Connection request sent successfully: senderId={}, receiverId={}",
                    senderId, receiverId);

        } catch (SQLException e) {
            logger.error("Failed to send connection request: senderId={}, receiverId={}",
                    senderId, receiverId, e);
            throw e;
        }
    }

    public List<Connection> getPendingRequests(int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM connections
                WHERE receiver_id = ? AND status = 'PENDING'
                """;

        logger.info("Fetching pending connection requests for userId={}", userId);

        List<Connection> requests = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSet(rs));
            }

            logger.info("Pending requests fetched: userId={}, count={}",
                    userId, requests.size());

        } catch (SQLException e) {
            logger.error("Error fetching pending requests for userId={}", userId, e);
            throw e;
        }
        return requests;
    }

    public void updateRequestStatus(int connectionId, String status) throws SQLException {

        String sql = "UPDATE connections SET status = ? WHERE connection_id = ?";

        logger.info("Updating connection status: connectionId={}, status={}",
                connectionId, status);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, connectionId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("No connection found to update: connectionId={}", connectionId);
            } else {
                logger.info("Connection status updated: connectionId={}, status={}",
                        connectionId, status);
            }

        } catch (SQLException e) {
            logger.error("Error updating connection status: connectionId={}",
                    connectionId, e);
            throw e;
        }
    }

    public List<Connection> getConnections(int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM connections
                WHERE status = 'ACCEPTED'
                AND (sender_id = ? OR receiver_id = ?)
                """;

        logger.info("Fetching connections for userId={}", userId);

        List<Connection> connections = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                connections.add(mapResultSet(rs));
            }

            logger.info("Connections fetched: userId={}, count={}",
                    userId, connections.size());

        } catch (SQLException e) {
            logger.error("Error fetching connections for userId={}", userId, e);
            throw e;
        }
        return connections;
    }

    private Connection mapResultSet(ResultSet rs) throws SQLException {

        Connection c = new Connection();

        c.setConnectionId(rs.getInt("connection_id"));
        c.setSenderId(rs.getInt("sender_id"));
        c.setReceiverId(rs.getInt("receiver_id"));
        c.setStatus(rs.getString("status"));

        Timestamp ts = rs.getTimestamp("requested_at");
        if (ts != null) {
            c.setRequestedAt(ts.toLocalDateTime());
        }

        return c;
    }

    public int getSenderIdByConnectionId(int connectionId) throws SQLException {

        String sql = """
                SELECT sender_id
                FROM connections
                WHERE connection_id = ?
                """;

        logger.info("Fetching senderId for connectionId={}", connectionId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, connectionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int senderId = rs.getInt("sender_id");
                logger.info("SenderId found: connectionId={}, senderId={}",
                        connectionId, senderId);
                return senderId;
            }

            logger.warn("No sender found for connectionId={}", connectionId);

        } catch (SQLException e) {
            logger.error("Error fetching senderId for connectionId={}",
                    connectionId, e);
            throw e;
        }
        return -1;
    }

    public void removeConnection(int userId, int otherUserId) throws SQLException {

        String sql = """
                DELETE FROM connections
                WHERE status = 'ACCEPTED'
                AND (
                    (sender_id = ? AND receiver_id = ?)
                    OR
                    (sender_id = ? AND receiver_id = ?)
                )
                """;

        logger.info("Removing connection between userId={} and otherUserId={}",
                userId, otherUserId);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, otherUserId);
            ps.setInt(3, otherUserId);
            ps.setInt(4, userId);

            int rows = ps.executeUpdate();

            logger.info("Connections removed count={}", rows);

        } catch (SQLException e) {
            logger.error("Error removing connection between userId={} and otherUserId={}",
                    userId, otherUserId, e);
            throw e;
        }
    }

    public boolean areUsersConnected(int userId1, int userId2) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM connections
                WHERE status = 'ACCEPTED'
                AND (
                    (sender_id = ? AND receiver_id = ?)
                    OR
                    (sender_id = ? AND receiver_id = ?)
                )
                """;

        logger.info("Checking connection between userId1={} and userId2={}",
                userId1, userId2);

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                boolean connected = rs.getInt(1) > 0;
                logger.info("Connection check result: userId1={}, userId2={}, connected={}",
                        userId1, userId2, connected);
                return connected;
            }

        } catch (SQLException e) {
            logger.error("Error checking connection between userId1={} and userId2={}",
                    userId1, userId2, e);
            throw e;
        }
        return false;
    }

    public void removeConnectionIfExists(int userId1, int userId2) throws SQLException {

        String sql = """
                DELETE FROM connections
                WHERE status = 'ACCEPTED'
                AND (
                    (sender_id = ? AND receiver_id = ?)
                    OR
                    (sender_id = ? AND receiver_id = ?)
                )
                """;

        logger.info("Removing connection if exists between userId1={} and userId2={}",
                userId1, userId2);

        try (var conn = DBConnectionUtil.getConnection();
             var ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            int rows = ps.executeUpdate();
            logger.info("removeConnectionIfExists affected rows={}", rows);

        } catch (SQLException e) {
            logger.error("Error removing connection if exists between userId1={} and userId2={}",
                    userId1, userId2, e);
            throw e;
        }
    }
}