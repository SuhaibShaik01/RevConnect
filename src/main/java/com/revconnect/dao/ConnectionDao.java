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

    // ================= CHECK IF ANY CONNECTION EXISTS =================
    public boolean connectionExists(int userId1, int userId2) throws SQLException {

        String sql = """
            SELECT 1
            FROM connections
            WHERE
                (sender_id = ? AND receiver_id = ?)
             OR (sender_id = ? AND receiver_id = ?)
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // ================= SEND CONNECTION REQUEST =================
    public void sendConnectionRequest(int senderId, int receiverId) throws SQLException {

        String sql = """
            INSERT INTO connections (sender_id, receiver_id, status)
            VALUES (?, ?, 'PENDING')
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.executeUpdate();
        }
    }

    // ================= GET PENDING REQUESTS =================
    public List<Connection> getPendingRequests(int userId) throws SQLException {

        String sql = """
            SELECT *
            FROM connections
            WHERE receiver_id = ? AND status = 'PENDING'
        """;

        List<Connection> requests = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSet(rs));
            }
        }
        return requests;
    }

    // ================= UPDATE REQUEST STATUS =================
    public void updateRequestStatus(int connectionId, String status) throws SQLException {

        String sql = """
            UPDATE connections
            SET status = ?
            WHERE connection_id = ?
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, connectionId);
            ps.executeUpdate();
        }
    }

    // ================= GET CONNECTIONS =================
    public List<Connection> getConnections(int userId) throws SQLException {

        String sql = """
            SELECT *
            FROM connections
            WHERE status = 'ACCEPTED'
            AND (sender_id = ? OR receiver_id = ?)
        """;

        List<Connection> connections = new ArrayList<>();

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                connections.add(mapResultSet(rs));
            }
        }
        return connections;
    }

    // ================= REMOVE CONNECTION =================
    public void removeConnection(int userId, int otherUserId) throws SQLException {

        String sql = """
            DELETE FROM connections
            WHERE status = 'ACCEPTED'
            AND (
                (sender_id = ? AND receiver_id = ?)
             OR (sender_id = ? AND receiver_id = ?)
            )
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, otherUserId);
            ps.setInt(3, otherUserId);
            ps.setInt(4, userId);

            ps.executeUpdate();
        }
    }

    // ================= CHECK IF USERS ARE CONNECTED =================
    public boolean areUsersConnected(int userId1, int userId2) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM connections
            WHERE status = 'ACCEPTED'
            AND (
                (sender_id = ? AND receiver_id = ?)
             OR (sender_id = ? AND receiver_id = ?)
            )
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // ================= GET SENDER ID (FIX FOR SERVICE) =================
    public int getSenderIdByConnectionId(int connectionId) throws SQLException {

        String sql = """
            SELECT sender_id
            FROM connections
            WHERE connection_id = ?
        """;

        try (var conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, connectionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("sender_id");
            }
        }
        return -1;
    }

    // ================= MAP RESULT =================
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

    public void removeConnectionIfExists(int blockerId, int blockedId) {

    }
}