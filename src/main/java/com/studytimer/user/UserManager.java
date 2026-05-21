package com.studytimer.user;

import com.studytimer.encrypt.PasswordEncrypt;

public class UserManager {
    private UserDAO userDAO;

    public UserManager(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public boolean register(String name, String password) {
        if (name == null || name.isBlank()) {
            return false;
        }

        if (password == null || password.isBlank()) {
            return false;
        }

        if (userDAO.getByName(name) != null) {
            return false;
        }

        userDAO.insert(new User(name, PasswordEncrypt.hashPassword(password)));
        return true;
    }

    public User login(String name, String password) {
        User user = userDAO.getByName(name);

        if (user == null) {
            return null;
        }

        if (PasswordEncrypt.verifyPassword(password, user.getPassword())) {
            return user;
        }

        return null;
    }
}