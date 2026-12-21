package com.ved.dao;

import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Favorite words of each user (table "favorites").
 */
public class FavoriteDAO {

    /** Saves a word as favorite. Saving it twice does nothing (INSERT IGNORE). */
    public void add(int userId, int wordId) throws SQLException {
        String sql = "INSERT IGNORE INTO favorites (user_id, word_id) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, wordId);
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    /** Removes a word from the favorites. */
    public void remove(int userId, int wordId) throws SQLException {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND word_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, wordId);
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    /** True if the user has saved this word. */
    public boolean isFavorite(int userId, int wordId) throws SQLException {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND word_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, wordId);
            rs = ps.executeQuery();
            return rs.next();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /** All favorite words of the user, newest first. */
    public List<Word> findByUser(int userId) throws SQLException {
        String sql = "SELECT " + WordDAO.COLUMNS_WITH_PREFIX + " FROM favorites f "
                   + "JOIN words w ON w.id = f.word_id "
                   + "WHERE f.user_id = ? ORDER BY f.added_at DESC, f.id DESC";
        List<Word> words = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                words.add(WordDAO.mapRow(rs));
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return words;
    }
}
