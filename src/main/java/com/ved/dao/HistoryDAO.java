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
 * Words each user has looked up (table "search_history").
 */
public class HistoryDAO {

    public static final int MAX_ITEMS = 100;

    /**
     * Records that the user looked up a word.
     * The old row of the same word is removed first, so each word appears once
     * and the newest look-up is on top.
     */
    public void add(int userId, int wordId) throws SQLException {
        Connection conn = null;
        PreparedStatement delete = null;
        PreparedStatement insert = null;
        try {
            conn = DBConnection.getConnection();
            delete = conn.prepareStatement(
                    "DELETE FROM search_history WHERE user_id = ? AND word_id = ?");
            delete.setInt(1, userId);
            delete.setInt(2, wordId);
            delete.executeUpdate();

            insert = conn.prepareStatement(
                    "INSERT INTO search_history (user_id, word_id) VALUES (?, ?)");
            insert.setInt(1, userId);
            insert.setInt(2, wordId);
            insert.executeUpdate();
        } finally {
            DBConnection.close(delete, null);
            DBConnection.close(insert, conn);
        }
    }

    /** The last MAX_ITEMS words the user looked up, newest first. */
    public List<Word> findRecent(int userId) throws SQLException {
        String sql = "SELECT " + WordDAO.COLUMNS_WITH_PREFIX + " FROM search_history h "
                   + "JOIN words w ON w.id = h.word_id "
                   + "WHERE h.user_id = ? ORDER BY h.searched_at DESC, h.id DESC LIMIT ?";
        List<Word> words = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, MAX_ITEMS);
            rs = ps.executeQuery();
            while (rs.next()) {
                words.add(WordDAO.mapRow(rs));
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return words;
    }

    /** Deletes the whole history of the user. Returns how many rows were deleted. */
    public int clear(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement("DELETE FROM search_history WHERE user_id = ?");
            ps.setInt(1, userId);
            return ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }
}
