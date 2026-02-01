package com.revconnect.service;

import com.revconnect.dao.ProfileDao;
import com.revconnect.dao.ConnectionDao;
import com.revconnect.dao.UserDao;
import com.revconnect.model.Profile;
import com.revconnect.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProfileService {

    private static final Logger logger =
            LogManager.getLogger(ProfileService.class);

    private final ProfileDao profileDao;
    private final ConnectionDao connectionDao;
    private final UserDao userDao;
    private final BlockService blockService;

    // ✅ DEFAULT constructor (for application)
    public ProfileService() {
        this(
                new ProfileDao(),
                new ConnectionDao(),
                new UserDao(),
                new BlockService()
        );
    }

    // ✅ TEST constructor (for Mockito)
    public ProfileService(
            ProfileDao profileDao,
            ConnectionDao connectionDao,
            UserDao userDao,
            BlockService blockService
    ) {
        this.profileDao = profileDao;
        this.connectionDao = connectionDao;
        this.userDao = userDao;
        this.blockService = blockService;
    }

    // ================= CREATE / UPDATE PROFILE =================
    public void createOrUpdateProfile(Profile profile) throws Exception {

        if (profile == null) {
            throw new Exception("Profile data is required");
        }

        if (profile.getUserId() <= 0) {
            throw new Exception("Invalid user");
        }

        Profile existing =
                profileDao.getProfileByUserId(profile.getUserId());

        if (existing == null) {
            profileDao.createProfile(profile);
        } else {
            profileDao.updateProfile(profile);
        }
    }

    // ================= VIEW PROFILE =================
    public Profile viewProfile(int viewerUserId, int targetUserId)
            throws Exception {

        if (viewerUserId <= 0 || targetUserId <= 0) {
            throw new Exception("Invalid user");
        }

        // SELF PROFILE
        if (viewerUserId == targetUserId) {
            Profile profile =
                    profileDao.getProfileByUserId(targetUserId);

            if (profile == null) {
                throw new Exception("Profile not created yet");
            }
            return profile;
        }

        User targetUser = userDao.getUserById(targetUserId);
        if (targetUser == null) {
            throw new Exception("User not found");
        }

        // BLOCK CHECK
        if (blockService.isBlocked(viewerUserId, targetUserId)
                || blockService.isBlocked(targetUserId, viewerUserId)) {
            throw new Exception("You cannot view this profile");
        }

        // PRIVATE PROFILE CHECK
        if (targetUser.isPrivate()) {
            boolean connected =
                    connectionDao.areUsersConnected(
                            viewerUserId, targetUserId
                    );

            if (!connected) {
                throw new Exception("This profile is private");
            }
        }

        Profile profile =
                profileDao.getProfileByUserId(targetUserId);

        if (profile == null) {
            throw new Exception("Profile not created yet");
        }

        return profile;
    }
}