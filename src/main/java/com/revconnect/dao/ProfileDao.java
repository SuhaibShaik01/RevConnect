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

    // ================= GET PROFILE =================
    public Profile getProfileByUserId(int userId) throws SQLException {

        String sql = "SELECT * FROM profiles WHERE user_id = ?";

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
                profile.setBusinessAddress(rs.getString("business_address"));
                profile.setSocialLinks(rs.getString("social_links"));
                return profile;
            }
        }
        return null;
    }

    // ================= CREATE PROFILE =================
    public void createProfile(Profile profile) throws SQLException {

        String sql = """
        INSERT INTO profiles
        (profile_id, user_id, name, bio, location, website, profile_pic,
         category, contact_info, business_hours, business_address, social_links)
        VALUES (PROFILE_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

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
            ps.setString(10, profile.getBusinessAddress());

            if ("BUSINESS".equalsIgnoreCase(profile.getCategory())) {
                ps.setString(11, profile.getSocialLinks());
            } else {
                ps.setNull(11, java.sql.Types.VARCHAR);
            }

            ps.executeUpdate();
        }
    }

    // ================= UPDATE PROFILE =================
    public void updateProfile(Profile profile) throws SQLException {

        String sql = """
            UPDATE profiles
            SET name = ?, bio = ?, location = ?, website = ?, profile_pic = ?,
                category = ?, contact_info = ?, business_hours = ?,
                business_address = ?, social_links = ?
            WHERE user_id = ?
        """;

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
            ps.setString(9, profile.getBusinessAddress());

            if ("BUSINESS".equalsIgnoreCase(profile.getCategory())) {
                ps.setString(10, profile.getSocialLinks());
            } else {
                ps.setNull(10, java.sql.Types.VARCHAR);
            }

            ps.setInt(11, profile.getUserId());
            ps.executeUpdate(); // ✅ NO commit()
        }
    }
}