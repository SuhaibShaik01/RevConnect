package com.revconnect.service;

import com.revconnect.dao.UserDao;
import com.revconnect.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_success() throws Exception {
        when(userDao.isEmailExists("a@test.com")).thenReturn(false);
        when(userDao.isUsernameExists("user")).thenReturn(false);

        authService.register(
                "a@test.com",
                "user",
                "pass",
                "PERSONAL"
        );

        verify(userDao).registerUser(any(User.class));
    }

    @Test
    void register_emailExists() throws Exception {
        when(userDao.isEmailExists("a@test.com")).thenReturn(true);

        Exception ex = assertThrows(
                Exception.class,
                () -> authService.register(
                        "a@test.com",
                        "user",
                        "pass",
                        "PERSONAL"
                )
        );

        assertEquals("Email already registered", ex.getMessage());
    }

    @Test
    void login_success() throws Exception {
        User user = new User();
        user.setPassword("pass");

        when(userDao.getUserByUsername("user")).thenReturn(user);

        User result = authService.login("user", "pass");

        assertNotNull(result);
    }

    @Test
    void login_wrongPassword() throws Exception {
        User user = new User();
        user.setPassword("correct");

        when(userDao.getUserByUsername("user")).thenReturn(user);

        Exception ex = assertThrows(
                Exception.class,
                () -> authService.login("user", "wrong")
        );

        assertEquals("Invalid password", ex.getMessage());
    }

    @Test
    void searchUsers_success() throws Exception {
        when(userDao.searchUsers("a", 1)).thenReturn(List.of(new User()));

        List<User> users = authService.searchUsers("a", 1);

        assertEquals(1, users.size());
    }
}