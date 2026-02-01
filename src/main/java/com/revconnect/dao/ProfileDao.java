package com.revconnect.dao;

import com.revconnect.model.Profile;
import com.revconnect.util.DBConnectionUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDao {

    private static final Logger logger =
            LogManager.getLogger(ProfileDao.class);

    public Profile getProfileByUserId(int userId) throws SQLException {

        String sql = """
            SELECT * FROM profiles
            WHERE user_id = ?
            """;

        logger.info("Fetching profile for userId={}", userId);

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Profile profile = new Profile();
                profile.setProfileId(rs.getInt("profile_id"));
                profile.setUserId(rs.getInt("user_id"));
                profile.setName(rs.getString("name"));
                profile.setBio(rs.getString("bio"));
                profile.setLocation(rs.getString("location"));
                profile.setWebsite(rs.getString("website"));
                profile.setProfilePic(rs.getString("profile_pic"));
                profile.setCategory(rs.getString("category"));
                profile.setContactInfo(rs.getString("contact_info"));
                profile.setBusinessHours(rs.getString("business_hours"));

                logger.info("Profile found for userId={}", userId);
                return profile;
            }

            logger.warn("Profile not found for userId={}", userId);

        } catch (SQLException e) {
            logger.error("Error fetching profile for userId={}", userId, e);
            throw e;
        }

        return null;
    }

    public void createProfile(Profile profile) throws SQLException {

        String sql = """
                INSERT INTO profiles
                (user_id, name, bio, location, website, profile_pic,
                 category, contact_info, business_hours)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        logger.info("Creating profile for userId={}", profile.getUserId());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getName());
            ps.setString(3, profile.getBio());
            ps.setString(4, profile.getLocation());
            ps.setString(5, profile.getWebsite());
            ps.setString(6, profile.getProfilePic());
            ps.setString(7, profile.getCategory());
            ps.setString(8, profile.getContactInfo());
            ps.setString(9, profile.getBusinessHours());

            ps.executeUpdate();

            logger.info("Profile created successfully for userId={}",
                    profile.getUserId());

        } catch (SQLException e) {
            logger.error("Error creating profile for userId={}",
                    profile.getUserId(), e);
            throw e;
        }
    }

    public void updateProfile(Profile profile) throws SQLException {

        String sql = """
                UPDATE profiles
                SET name = ?, bio = ?, location = ?, website = ?, profile_pic = ?,
                    category = ?, contact_info = ?, business_hours = ?
                WHERE user_id = ?
                """;

        logger.info("Updating profile for userId={}", profile.getUserId());

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, profile.getName());
            ps.setString(2, profile.getBio());
            ps.setString(3, profile.getLocation());
            ps.setString(4, profile.getWebsite());
            ps.setString(5, profile.getProfilePic());
            ps.setString(6, profile.getCategory());
            ps.setString(7, profile.getContactInfo());
            ps.setString(8, profile.getBusinessHours());
            ps.setInt(9, profile.getUserId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                logger.warn("Profile update failed (no rows affected) for userId={}",
                        profile.getUserId());
            } else {
                logger.info("Profile updated successfully for userId={}",
                        profile.getUserId());
            }

        } catch (SQLException e) {
            logger.error("Error updating profile for userId={}",
                    profile.getUserId(), e);
            throw e;
        }
    }
}