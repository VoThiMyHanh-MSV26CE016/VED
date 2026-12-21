package com.ved.dao;

import com.ved.exception.UserValidationException;
import com.ved.model.User;
import com.ved.util.DBConnection;
import com.ved.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Registers users and checks logins (table "users").
 */
public class UserDAO {

    private static final int ERROR_DUPLICATE = 1062;

    /**
     * Creates a new normal user. Check the input with User.validateUsername()
     * and User.validateNewPassword() first.
     */
    public User register(String username, String password)
            throws SQLException, UserValidationException {
        String name = username.trim();
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);

        String sql = "INSERT INTO users (username, password_hash, salt, role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, User.ROLE_USER);
            ps.executeUpdate();

            keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : 0;
            return new User(id, name, User.ROLE_USER);
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICATE) {
                throw new UserValidationException("This username is already taken.");
            }
            throw e;
        } finally {
            DBConnection.close(keys, ps, conn);
        }
    }

    /**
     * Returns the user if the username and password are correct.
     * Throws UserValidationException with the same message for a wrong username
     * or a wrong password, so nobody can guess which usernames exist.
     */
    public User login(String username, String password)
            throws SQLException, UserValidationException {
        String name = (username == null) ? "" : username.trim();
        String pass = (password == null) ? "" : password;
        if (name.isEmpty() || pass.isEmpty()) {
            throw new UserValidationException("Please enter your username and password.");
        }

        String sql = "SELECT id, username, password_hash, salt, role FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            rs = ps.executeQuery();
            if (rs.next() && PasswordUtil.verifyPassword(pass,
                    rs.getString("salt"), rs.getString("password_hash"))) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
            }
            throw new UserValidationException("Wrong username or password.");
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /** Changes the password after checking the current one. */
    public void changePassword(int userId, String currentPassword, String newPassword)
            throws SQLException, UserValidationException {
        String sql = "SELECT password_hash, salt FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (!rs.next() || !PasswordUtil.verifyPassword(
                    currentPassword, rs.getString("salt"), rs.getString("password_hash"))) {
                throw new UserValidationException("Current password is wrong.");
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        updatePassword("UPDATE users SET password_hash = ?, salt = ? WHERE id = ?",
                String.valueOf(userId), newPassword);
    }

    /**
     * Admin only: sets a new password for a user who forgot it.
     * Returns false if no user has this name.
     */
    public boolean resetPassword(String username, String newPassword) throws SQLException {
        return updatePassword("UPDATE users SET password_hash = ?, salt = ? WHERE username = ?",
                username.trim(), newPassword);
    }

    /**
     * Saves a new salt + hash. sql is one of the two fixed UPDATE statements above;
     * key is the user id or the username (MySQL turns the text "5" into the number 5).
     */
    private boolean updatePassword(String sql, String key, String newPassword)
            throws SQLException {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(newPassword, salt);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setString(3, key);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    /** The day the account was created, e.g. 2026-12-18. */
    public LocalDate getCreatedDate(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement("SELECT created_at FROM users WHERE id = ?");
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            return rs.next() ? rs.getTimestamp(1).toLocalDateTime().toLocalDate() : null;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }
}
