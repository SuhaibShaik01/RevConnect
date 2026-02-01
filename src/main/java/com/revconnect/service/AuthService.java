package com.revconnect.service;

import com.revconnect.dao.UserDao;
import com.revconnect.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class AuthService {

    private static final Logger logger =
            LogManager.getLogger(AuthService.class);

    private final UserDao userDao;

    // ✅ Default constructor (used by application)
    public AuthService() {
        this(new UserDao());
    }

    // ✅ Constructor for Mockito tests
    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public void register(String email, String username,
                         String password, String role) throws Exception {

        if (email == null || email.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isBlank()
                || role == null || role.isBlank()) {

            throw new Exception("All fields are required");
        }

        if (userDao.isEmailExists(email)) {
            throw new Exception("Email already registered");
        }

        if (userDao.isUsernameExists(username)) {
            throw new Exception("Username already taken");
        }

        if (!role.equals("PERSONAL")
                && !role.equals("CREATOR")
                && !role.equals("BUSINESS")) {

            throw new Exception("Invalid role selected");
        }

        User user = new User(email, username, password, role);
        userDao.registerUser(user);
    }

    public User login(String username, String password) throws Exception {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {

            throw new Exception("Username and password required");
        }

        User user = userDao.getUserByUsername(username);

        if (user == null) {
            throw new Exception("User not found");
        }

        if (!user.getPassword().equals(password)) {
            throw new Exception("Invalid password");
        }

        return user;
    }

    public List<User> searchUsers(String keyword, int currentUserId)
            throws Exception {

        if (keyword == null || keyword.isBlank()) {
            throw new Exception("Search keyword cannot be empty");
        }

        return userDao.searchUsers(keyword, currentUserId);
    }
}