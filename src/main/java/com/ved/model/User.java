package com.ved.model;

import com.ved.exception.UserValidationException;

/**
 * A person who uses the app. The password is never stored here.
 */
public class User {

    public static final String ROLE_ADMIN = "admin"; // may add, edit and delete dictionary words
    public static final String ROLE_USER = "user";   // may only look up and study

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 30;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 50;

    // Letters, digits and underscore only
    private static final String USERNAME_PATTERN = "[A-Za-z0-9_]+";

    private int id;
    private String username;
    private String role;

    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /** Checks a username typed by the user. */
    public static void validateUsername(String username) throws UserValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new UserValidationException("Username is required.");
        }
        String name = username.trim();
        if (name.length() < MIN_USERNAME_LENGTH || name.length() > MAX_USERNAME_LENGTH) {
            throw new UserValidationException("Username must be " + MIN_USERNAME_LENGTH
                    + " to " + MAX_USERNAME_LENGTH + " characters.");
        }
        if (!name.matches(USERNAME_PATTERN)) {
            throw new UserValidationException(
                    "Username may only contain letters, digits and underscores.");
        }
    }

    /** Checks a new password and its confirmation. */
    public static void validateNewPassword(String password, String confirm)
            throws UserValidationException {
        if (password == null || password.isEmpty()) {
            throw new UserValidationException("Password is required.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new UserValidationException("Password must be " + MIN_PASSWORD_LENGTH
                    + " to " + MAX_PASSWORD_LENGTH + " characters.");
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            throw new UserValidationException(
                    "Password must contain at least one letter and one digit.");
        }
        if (!password.equals(confirm)) {
            throw new UserValidationException("Passwords do not match.");
        }
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
