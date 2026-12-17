package com.ved;

import com.ved.exception.WordValidationException;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class VED {

    public static void main(String[] args) {
        testConnection();
        testWordValidation();
    }

    private static void testConnection() {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            System.out.println("Connected successfully!");
        } catch (SQLException e) {
            System.out.println(DBConnection.getFriendlyMessage(e));
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Could not close the connection.");
            }
        }
    }

    private static void testWordValidation() {
        Word[] samples = {
            new Word("  Hello  ", "/həˈləʊ/", "interjection", "xin chào", "", Word.LANG_EN),
            new Word("cá", "", "noun", "fish", "", Word.LANG_VI),
            new Word("", "", "", "something", "", Word.LANG_EN),
            new Word("hello123", "", "", "xin chào", "", Word.LANG_EN),
            new Word("table", "", "", "", "", Word.LANG_EN),
            new Word("table", "", "", "cái bàn", "", "fr")
        };
        for (Word w : samples) {
            try {
                w.validate();
                System.out.println("OK: \"" + w + "\"");
            } catch (WordValidationException e) {
                System.out.println("Invalid: \"" + w + "\" -> " + e.getMessage());
            }
        }
    }
}