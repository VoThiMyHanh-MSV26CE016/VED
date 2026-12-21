package com.ved.dao;

import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Study progress: flashcards, quiz results and the daily study log.
 */
public class StudyDAO {

    // ---------- Daily log (chart + streak) ----------

    /** Counts one study action (look-up, flashcard, quiz answer) for today. */
    public void logActivity(int userId) throws SQLException {
        String sql = "INSERT INTO study_log (user_id, study_date, actions) VALUES (?, ?, 1) "
                   + "ON DUPLICATE KEY UPDATE actions = actions + 1";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    /** Actions of the last 7 days: index 0 = 6 days ago, index 6 = today. */
    public int[] getLast7Days(int userId) throws SQLException {
        int[] result = new int[7];
        LocalDate today = LocalDate.now();
        String sql = "SELECT study_date, actions FROM study_log "
                   + "WHERE user_id = ? AND study_date > ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(today.minusDays(7)));
            rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate day = rs.getDate("study_date").toLocalDate();
                int index = 6 - (int) (today.toEpochDay() - day.toEpochDay());
                if (index >= 0 && index <= 6) {
                    result[index] = rs.getInt("actions");
                }
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return result;
    }

    /**
     * Number of days in a row the user has studied, ending today
     * (or yesterday, so the streak is not lost before the user studies today).
     */
    public int getStreak(int userId) throws SQLException {
        String sql = "SELECT study_date FROM study_log WHERE user_id = ? ORDER BY study_date DESC";
        List<LocalDate> days = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                days.add(rs.getDate(1).toLocalDate());
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return countStreak(days, LocalDate.now());
    }

    /** days must be newest first. Public and static so it is easy to test. */
    public static int countStreak(List<LocalDate> days, LocalDate today) {
        if (days.isEmpty()) {
            return 0;
        }
        LocalDate expected = today;
        if (!days.get(0).equals(today)) {
            expected = today.minusDays(1); // not studied yet today: start from yesterday
        }
        int streak = 0;
        for (LocalDate day : days) {
            if (day.equals(expected)) {
                streak++;
                expected = expected.minusDays(1);
            } else {
                break; // a gap: the streak ends
            }
        }
        return streak;
    }

    // ---------- Flashcards ----------

    /** Saves whether the user knows a word (insert, or update if it exists). */
    public void saveFlashcard(int userId, int wordId, boolean known) throws SQLException {
        String sql = "INSERT INTO flashcard_progress (user_id, word_id, known) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE known = VALUES(known)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, wordId);
            ps.setBoolean(3, known);
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public int countKnownWords(int userId) throws SQLException {
        return countInt("SELECT COUNT(*) FROM flashcard_progress WHERE user_id = ? AND known = TRUE",
                userId);
    }

    // ---------- Quiz ----------

    public void saveQuizResult(int userId, int score, int total) throws SQLException {
        String sql = "INSERT INTO quiz_results (user_id, score, total) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, score);
            ps.setInt(3, total);
            ps.executeUpdate();
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public int countQuizzes(int userId) throws SQLException {
        return countInt("SELECT COUNT(*) FROM quiz_results WHERE user_id = ?", userId);
    }

    /** Average quiz score in percent (0-100), or 0 if no quiz yet. */
    public int getQuizAveragePercent(int userId) throws SQLException {
        return countInt("SELECT COALESCE(ROUND(SUM(score) * 100 / SUM(total)), 0) "
                + "FROM quiz_results WHERE user_id = ?", userId);
    }

    public int countLookedUpWords(int userId) throws SQLException {
        return countInt("SELECT COUNT(*) FROM search_history WHERE user_id = ?", userId);
    }

    /** Runs a query that returns one number, with the user id as its only parameter. */
    private int countInt(String sql, int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }
}
