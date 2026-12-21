package com.ved.dao;

import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes words in the database (table "words").
 * Call word.validate() before insert() or update().
 */
public class WordDAO implements GenericDAO<Word> {

    public static final int DEFAULT_LIMIT = 50;
    public static final int MAX_LIMIT = 500;

    private static final String COLUMNS =
        "id, word, pronunciation, word_type, meaning, example, lang";
    // Same columns with the table alias "w.", for queries that JOIN other tables
    public static final String COLUMNS_WITH_PREFIX =
        "w.id, w.word, w.pronunciation, w.word_type, w.meaning, w.example, w.lang";

    @Override
    public boolean insert(Word word) throws SQLException {
        String sql = "INSERT INTO words (word, pronunciation, word_type, meaning, example, lang) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, word.getWord());
            ps.setString(2, word.getPronunciation());
            ps.setString(3, word.getWordType());
            ps.setString(4, word.getMeaning());
            ps.setString(5, word.getExample());
            ps.setString(6, word.getLang());
            int rows = ps.executeUpdate();

            // Read the id that MySQL created (AUTO_INCREMENT)
            keys = ps.getGeneratedKeys();
            if (keys.next()) {
                word.setId(keys.getInt(1));
            }
            return rows > 0;
        } finally {
            DBConnection.close(keys, ps, conn);
        }
    }

    @Override
    public boolean update(Word word) throws SQLException {
        String sql = "UPDATE words SET word = ?, pronunciation = ?, word_type = ?, "
                   + "meaning = ?, example = ?, lang = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, word.getWord());
            ps.setString(2, word.getPronunciation());
            ps.setString(3, word.getWordType());
            ps.setString(4, word.getMeaning());
            ps.setString(5, word.getExample());
            ps.setString(6, word.getLang());
            ps.setInt(7, word.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM words WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    @Override
    public Word findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM words WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /** Finds a word by its exact text in one direction. Returns null if not found. */
    public Word findByWord(String text, String lang) throws SQLException {
        // Use the same cleaning rules as the Word class
        Word key = new Word(text, "", "", "", "", lang);
        String sql = "SELECT " + COLUMNS + " FROM words WHERE lang = ? AND word = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, key.getLang());
            ps.setString(2, key.getWord());
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /** Words that start with the keyword, at most DEFAULT_LIMIT results. */
    public List<Word> searchByPrefix(String keyword, String lang) throws SQLException {
        return searchByPrefix(keyword, lang, DEFAULT_LIMIT);
    }

    /**
     * Words that start with the keyword, in one direction ("en" or "vi").
     * Ignores upper/lower case and Vietnamese accents
     * ("ca" finds "ca" and "cá", "dep" finds "đẹp").
     * An empty keyword returns the first words in A-Z order.
     */
    public List<Word> searchByPrefix(String keyword, String lang, int limit) throws SQLException {
        if (!Word.LANG_EN.equals(lang) && !Word.LANG_VI.equals(lang)) {
            throw new IllegalArgumentException("Language must be \"en\" or \"vi\".");
        }
        if (limit <= 0 || limit > MAX_LIMIT) {
            limit = DEFAULT_LIMIT;
        }
        String clean = (keyword == null) ? "" : keyword.trim().replaceAll("\\s+", " ");
        String exact = clean.toLowerCase(); // the word exactly as typed, shown first if it exists
        // "đ" is its own letter in MySQL, so treat it as "d" on both sides
        clean = clean.replace('đ', 'd').replace('Đ', 'd');
        String pattern = escapeLike(clean) + "%";

        String sql = "SELECT " + COLUMNS + " FROM words "
                   + "WHERE lang = ? "
                   + "AND REPLACE(word, 'đ', 'd') COLLATE utf8mb4_unicode_ci LIKE ? "
                   // 1) the exact word first ("đẹp" before "dép"),
                   // 2) A-Z ignoring accents, 3) "ca" before "cá" when they tie
                   + "ORDER BY (word = ?) DESC, word COLLATE utf8mb4_unicode_ci, word "
                   + "LIMIT ?";
        List<Word> results = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, lang);
            ps.setString(2, pattern);
            ps.setString(3, exact);
            ps.setInt(4, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /** Number of words in one direction. */
    public int countByLang(String lang) throws SQLException {
        String sql = "SELECT COUNT(*) FROM words WHERE lang = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, lang);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            DBConnection.close(rs, ps, conn);
        }
    }

    /**
     * Word of the day: a simple English word (one word, 5-10 letters, with pronunciation).
     * The same date always gives the same word, so no extra table is needed.
     */
    public Word findWordOfTheDay(LocalDate date) throws SQLException {
        String where = "WHERE lang = 'en' AND pronunciation <> '' "
                     + "AND word NOT LIKE '% %' AND CHAR_LENGTH(word) BETWEEN 5 AND 10";
        Connection conn = null;
        PreparedStatement countPs = null;
        PreparedStatement wordPs = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            countPs = conn.prepareStatement("SELECT COUNT(*) FROM words " + where);
            rs = countPs.executeQuery();
            int count = rs.next() ? rs.getInt(1) : 0;
            rs.close();
            if (count == 0) {
                return null;
            }
            // Day number since 1970 -> position in the list (different every day)
            int offset = (int) (date.toEpochDay() * 7919 % count); // 7919: a prime, to jump around
            wordPs = conn.prepareStatement("SELECT " + COLUMNS + " FROM words " + where
                    + " ORDER BY id LIMIT 1 OFFSET ?");
            wordPs.setInt(1, offset);
            rs = wordPs.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } finally {
            DBConnection.close(countPs, null);
            DBConnection.close(rs, wordPs, conn);
        }
    }

    /**
     * Random simple English words, for Flashcards and Quiz
     * (one word, 3-10 letters, with pronunciation, so they are common words).
     */
    public List<Word> findRandomWords(int count) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM words WHERE lang = 'en' "
                   + "AND pronunciation <> '' AND word NOT LIKE '% %' "
                   + "AND CHAR_LENGTH(word) BETWEEN 3 AND 10 ORDER BY RAND() LIMIT ?";
        List<Word> words = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, count);
            rs = ps.executeQuery();
            while (rs.next()) {
                words.add(mapRow(rs));
            }
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return words;
    }

    /** Turns the current row of the result set into a Word object. */
    public static Word mapRow(ResultSet rs) throws SQLException {
        return new Word(
            rs.getInt("id"),
            rs.getString("word"),
            rs.getString("pronunciation"),
            rs.getString("word_type"),
            rs.getString("meaning"),
            rs.getString("example"),
            rs.getString("lang")
        );
    }

    /** Makes % and _ normal characters, so typing "%" does not match every word. */
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\")
                   .replace("%", "\\%")
                   .replace("_", "\\_");
    }
}
