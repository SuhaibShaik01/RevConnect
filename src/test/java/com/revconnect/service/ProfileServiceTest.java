package com.revconnect.service;

import com.revconnect.dao.ProfileDao;
import com.revconnect.dao.ConnectionDao;
import com.revconnect.dao.UserDao;
import com.revconnect.model.Profile;
import com.revconnect.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileDao profileDao;

    @Mock
    private ConnectionDao connectionDao;

    @Mock
    private UserDao userDao;

    @Mock
    private BlockService blockService;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void createProfile_success() throws Exception {
        Profile profile = new Profile();
        profile.setUserId(1);

        when(profileDao.getProfileByUserId(1)).thenReturn(null);

        profileService.createOrUpdateProfile(profile);

        verify(profileDao).createProfile(profile);
    }

    @Test
    void updateProfile_success() throws Exception {
        Profile profile = new Profile();
        profile.setUserId(1);

        when(profileDao.getProfileByUserId(1)).thenReturn(new Profile());

        profileService.createOrUpdateProfile(profile);

        verify(profileDao).updateProfile(profile);
    }

    @Test
    void viewSelfProfile_success() throws Exception {
        Profile profile = new Profile();
        when(profileDao.getProfileByUserId(1)).thenReturn(profile);

        Profile result = profileService.viewProfile(1, 1);

        assertNotNull(result);
    }

    @Test
    void viewOtherProfile_publicUser() throws Exception {
        User user = new User();
        user.setPrivate(false);

        when(userDao.getUserById(2)).thenReturn(user);
        when(blockService.isBlocked(anyInt(), anyInt())).thenReturn(false);
        when(profileDao.getProfileByUserId(2)).thenReturn(new Profile());

        Profile result = profileService.viewProfile(1, 2);

        assertNotNull(result);
    }

    @Test
    void viewPrivateProfile_notConnected() throws Exception {
        User user = new User();
        user.setPrivate(true);

        when(userDao.getUserById(2)).thenReturn(user);
        when(blockService.isBlocked(anyInt(), anyInt())).thenReturn(false);
        when(connectionDao.areUsersConnected(1, 2)).thenReturn(false);

        Exception ex = assertThrows(
                Exception.class,
                () -> profileService.viewProfile(1, 2)
        );

        assertEquals("This profile is private", ex.getMessage());
    }
}