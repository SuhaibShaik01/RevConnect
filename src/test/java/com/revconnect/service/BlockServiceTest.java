package com.revconnect.service;

import com.revconnect.dao.BlockDao;
import com.revconnect.dao.ConnectionDao;
import com.revconnect.dao.UserDao;
import com.revconnect.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BlockServiceTest {

    @Mock
    private BlockDao blockDao;

    @Mock
    private ConnectionDao connectionDao;

    @Mock
    private UserDao userDao;

    @InjectMocks
    private BlockService blockService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        blockService = new BlockService(blockDao, connectionDao, userDao);
    }

    // ===================== BLOCK USER =====================

    @Test
    void blockUser_success() throws Exception {

        int blockerId = 1;
        int blockedId = 2;

        when(userDao.getUserById(blockedId))
                .thenReturn(new User());

        when(blockDao.isBlocked(blockerId, blockedId))
                .thenReturn(false);

        blockService.blockUser(blockerId, blockedId);

        verify(connectionDao)
                .removeConnectionIfExists(blockerId, blockedId);

        verify(blockDao)
                .blockUser(blockerId, blockedId);
    }

    @Test
    void blockUser_invalidUser() {

        Exception ex = assertThrows(Exception.class, () ->
                blockService.blockUser(0, 2)
        );

        assertEquals("Invalid user", ex.getMessage());
    }

    @Test
    void blockUser_selfBlock() {

        Exception ex = assertThrows(Exception.class, () ->
                blockService.blockUser(1, 1)
        );

        assertEquals("You cannot block yourself", ex.getMessage());
    }

    @Test
    void blockUser_userNotFound() throws Exception {

        when(userDao.getUserById(2)).thenReturn(null);

        Exception ex = assertThrows(Exception.class, () ->
                blockService.blockUser(1, 2)
        );

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void blockUser_alreadyBlocked() throws Exception {

        when(userDao.getUserById(2))
                .thenReturn(new User());

        when(blockDao.isBlocked(1, 2))
                .thenReturn(true);

        Exception ex = assertThrows(Exception.class, () ->
                blockService.blockUser(1, 2)
        );

        assertEquals("User already blocked", ex.getMessage());
    }

    // ===================== UNBLOCK USER =====================

    @Test
    void unblockUser_success() throws Exception {

        when(userDao.getUserById(2))
                .thenReturn(new User());

        when(blockDao.isBlocked(1, 2))
                .thenReturn(true);

        when(blockDao.unblockUser(1, 2))
                .thenReturn(1);

        blockService.unblockUser(1, 2);

        verify(blockDao)
                .unblockUser(1, 2);
    }

    @Test
    void unblockUser_notBlocked() throws Exception {

        when(userDao.getUserById(2))
                .thenReturn(new User());

        when(blockDao.isBlocked(1, 2))
                .thenReturn(false);

        Exception ex = assertThrows(Exception.class, () ->
                blockService.unblockUser(1, 2)
        );

        assertEquals("User is not blocked", ex.getMessage());
    }

    @Test
    void unblockUser_dbFailure() throws Exception {

        when(userDao.getUserById(2))
                .thenReturn(new User());

        when(blockDao.isBlocked(1, 2))
                .thenReturn(true);

        when(blockDao.unblockUser(1, 2))
                .thenReturn(0);

        Exception ex = assertThrows(Exception.class, () ->
                blockService.unblockUser(1, 2)
        );

        assertEquals("Failed to unblock user", ex.getMessage());
    }

    // ===================== IS BLOCKED =====================

    @Test
    void isBlocked_true() throws Exception {

        when(blockDao.isBlocked(1, 2))
                .thenReturn(true);

        boolean result = blockService.isBlocked(1, 2);

        assertTrue(result);
    }

    @Test
    void isBlocked_false() throws Exception {

        when(blockDao.isBlocked(1, 2))
                .thenReturn(false);

        boolean result = blockService.isBlocked(1, 2);

        assertFalse(result);
    }
}