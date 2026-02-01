package com.revconnect.dao;

import com.revconnect.model.User;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    private static final Logger logger =
            LogManager.getLogger(UserDao.class);

    public boolean isEmailExists(String email) throws SQLException {

        String sql = "SELECT user_id FROM users WHERE email = ?";

        logger.info("Checking if email exists: {}", email);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();

            logger.info("Email exists [{}]: {}", email, exists);
            return exists;

        } catch (SQLException e) {
            logger.error("Error checking email existence: {}", email, e);
            throw e;
        }
    }

    public boolean isUsernameExists(String username) throws SQLException {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        logger.info("Checking if username exists: {}", username);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();

            logger.info("Username exists [{}]: {}", username, exists);
            return exists;

        } catch (SQLException e) {
            logger.error("Error checking username existence: {}", username, e);
            throw e;
        }
    }

    public void registerUser(User user) throws SQLException {

        String sql = """
                INSERT INTO users (email, username, password, role, is_private)
                VALUES (?, ?, ?, ?, ?)
                """;

        logger.info("Registering user: {}", user.getUsername());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getEmail());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.isPrivate() ? "Y" : "N");

            ps.executeUpdate();

            logger.info("User registered successfully: {}", user.getUsername());

        } catch (SQLException e) {
            logger.error("Error registering user: {}", user.getUsername(), e);
            throw e;
        }
    }

    public User getUserByUsername(String username) throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        logger.info("Fetching user by username: {}", username);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setPassword(rs.getString("password"));

                logger.info("User found: {}", username);
                return user;
            }

            logger.warn("User not found by username: {}", username);
            return null;

        } catch (SQLException e) {
            logger.error("Error fetching user by username: {}", username, e);
            throw e;
        }
    }

    public User getUserById(int userId) throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        logger.info("Fetching user by ID: {}", userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setPassword(rs.getString("password"));

                logger.info("User found with ID: {}", userId);
                return user;
            }

            logger.warn("User not found with ID: {}", userId);
            return null;

        } catch (SQLException e) {
            logger.error("Error fetching user by ID: {}", userId, e);
            throw e;
        }
    }

    public List<User> searchUsers(String keyword, int currentUserId)
            throws SQLException {

        String sql = """
        SELECT *
        FROM users u
        WHERE
            LOWER(u.username) LIKE ?
            AND u.user_id != ?
            AND NOT EXISTS (
                SELECT 1
                FROM blocked_users b
                WHERE
                    (b.blocker_id = ? AND b.blocked_id = u.user_id)
                    OR
                    (b.blocker_id = u.user_id AND b.blocked_id = ?)
            )
        ORDER BY u.username
        """;

        logger.info("Searching users with keyword='{}' by userId={}",
                keyword, currentUserId);

        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ps.setInt(2, currentUserId);
            ps.setInt(3, currentUserId);
            ps.setInt(4, currentUserId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

            logger.info("Search returned {} user(s)", users.size());
            return users;

        } catch (SQLException e) {
            logger.error("Error searching users with keyword={}", keyword, e);
            throw e;
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {

        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setPrivate("Y".equals(rs.getString("is_private")));

        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return user;
    }
}