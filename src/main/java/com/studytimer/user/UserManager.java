package com.studytimer.user;

public class UserManager {
    private UserDAO userDAO;

    public UserManager(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public boolean register(String name, int age, String gender, String password) {
        if (name == null || name.isBlank()) {
            return false;
        }

        if (password == null || password.isBlank()) {
            return false;
        }

        User existingUser = userDAO.getByName(name);

        if (existingUser != null) {
            return false;
        }

        User newUser = new User(name, age, gender, password);
        userDAO.insert(newUser);

        return true;
    }

    public User login(String name, String password) {
        User user = userDAO.getByName(name);

        if (user == null) {
            return null;
        }

        if (user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }
}