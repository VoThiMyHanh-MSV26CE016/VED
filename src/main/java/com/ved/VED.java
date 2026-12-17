package com.ved;

import com.ved.dao.WordDAO;
import com.ved.exception.WordValidationException;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.SQLException;
import java.util.List;

public class VED {

    public static void main(String[] args) {
        WordDAO dao = new WordDAO();
        try {
            testSearch(dao);
            testInsertUpdateDelete(dao);
        } catch (SQLException e) {
            System.out.println(DBConnection.getFriendlyMessage(e));
        }
    }

    private static void testSearch(WordDAO dao) throws SQLException {
        System.out.println("== Search ==");
        System.out.println("EN words: " + dao.countByLang(Word.LANG_EN)
                + ", VI words: " + dao.countByLang(Word.LANG_VI));
        printResults("EN 'b'", dao.searchByPrefix("b", Word.LANG_EN));
        printResults("EN 'BOO'", dao.searchByPrefix("BOO", Word.LANG_EN));
        printResults("VI 'ca'", dao.searchByPrefix("ca", Word.LANG_VI));
        printResults("VI 'dep'", dao.searchByPrefix("dep", Word.LANG_VI));
        printResults("EN '%'", dao.searchByPrefix("%", Word.LANG_EN));
        printResults("EN ''", dao.searchByPrefix("", Word.LANG_EN));
    }

    private static void testInsertUpdateDelete(WordDAO dao) throws SQLException {
        System.out.println("== Insert / Update / Delete ==");

        // Remove the test word if an earlier run left it behind
        Word old = dao.findByWord("zebra", Word.LANG_EN);
        if (old != null) {
            dao.delete(old.getId());
        }

        Word zebra = new Word("Zebra", "/ˈzeb.rə/", "noun", "ngựa vằn", "", Word.LANG_EN);
        try {
            zebra.validate();
        } catch (WordValidationException e) {
            System.out.println("Invalid word: " + e.getMessage());
            return;
        }
        dao.insert(zebra);
        System.out.println("Inserted: " + zebra + " (id = " + zebra.getId() + ")");

        // Try to insert the same word again
        try {
            dao.insert(new Word("zebra", "", "noun", "con ngựa vằn", "", Word.LANG_EN));
        } catch (SQLException e) {
            System.out.println("Insert again: " + DBConnection.getFriendlyMessage(e));
        }

        zebra.setMeaning("con ngựa vằn");
        dao.update(zebra);
        System.out.println("Updated meaning: " + dao.findById(zebra.getId()).getMeaning());

        dao.delete(zebra.getId());
        Word deleted = dao.findById(zebra.getId());
        System.out.println("After delete: " + (deleted == null ? "not found" : "still there"));
    }

    private static void printResults(String title, List<Word> words) {
        System.out.println(title + " -> " + words.size() + " result(s): " + words);
    }
}