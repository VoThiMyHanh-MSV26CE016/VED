package com.ved.view;

import com.ved.dao.WordDAO;
import com.ved.exception.WordValidationException;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Dialog to add a new word or edit an existing one.
 * After it closes, getSavedWord() returns the saved word, or null if cancelled.
 */
public class WordDialog extends JDialog {

    private static final String[] DIRECTIONS = {
        "English word, Vietnamese meaning", "Vietnamese word, English meaning"
    };
    private static final String[] WORD_TYPES = {
        "", "noun", "verb", "adjective", "adverb", "pronoun",
        "preposition", "conjunction", "interjection", "phrase"
    };

    private final WordDAO wordDAO = new WordDAO();
    private final Word editingWord; // null when adding a new word
    private Word savedWord;         // stays null if the user cancels

    private final JComboBox<String> directionBox = new JComboBox<>(DIRECTIONS);
    private final JTextField wordField = new JTextField(25);
    private final JTextField pronunciationField = new JTextField(25);
    private final JComboBox<String> typeBox = new JComboBox<>(WORD_TYPES);
    private final JTextArea meaningArea = new JTextArea(4, 25);
    private final JTextArea exampleArea = new JTextArea(3, 25);
    private final RoundedButton saveButton = new RoundedButton("Save", RoundedButton.FILLED);
    private final RoundedButton cancelButton = new RoundedButton("Cancel", RoundedButton.OUTLINE);

    /** Opens the dialog to add a new word in the given direction ("en" or "vi"). */
    public WordDialog(JFrame owner, String lang) {
        this(owner, null, lang);
    }

    /** Opens the dialog to edit an existing word. */
    public WordDialog(JFrame owner, Word word) {
        this(owner, word, word.getLang());
    }

    private WordDialog(JFrame owner, Word word, String lang) {
        super(owner, (word == null) ? "Add Word" : "Edit Word", true); // true = modal
        this.editingWord = word;

        buildLayout();
        fillForm(word, lang);

        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    /** The word that was saved, or null if the user cancelled. */
    public Word getSavedWord() {
        return savedWord;
    }

    // ---------- Layout ----------

    private void buildLayout() {
        typeBox.setEditable(true); // the user may also type a word type that is not in the list
        setupTextArea(meaningArea);
        setupTextArea(exampleArea);
        styleField(wordField);
        styleField(pronunciationField);
        directionBox.setFont(Theme.FONT_NORMAL);
        directionBox.setBackground(Theme.CARD);
        typeBox.setFont(Theme.FONT_NORMAL);
        typeBox.setBackground(Theme.CARD);

        // Labels on the left, inputs on the right. Both use 4 equal rows, so they line up.
        JPanel labelPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        labelPanel.setOpaque(false);
        labelPanel.add(Theme.label("Direction:", Theme.FONT_NORMAL, Theme.TEXT));
        labelPanel.add(Theme.label("Word *:", Theme.FONT_NORMAL, Theme.TEXT));
        labelPanel.add(Theme.label("Pronunciation:", Theme.FONT_NORMAL, Theme.TEXT));
        labelPanel.add(Theme.label("Word type:", Theme.FONT_NORMAL, Theme.TEXT));

        JPanel inputPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        inputPanel.setOpaque(false);
        inputPanel.add(directionBox);
        inputPanel.add(wordField);
        inputPanel.add(pronunciationField);
        inputPanel.add(typeBox);

        JPanel fieldsPanel = new JPanel(new BorderLayout(10, 0));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(labelPanel, BorderLayout.WEST);
        fieldsPanel.add(inputPanel, BorderLayout.CENTER);

        // Meaning and example: two text areas with scroll bars
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        textPanel.setOpaque(false);
        textPanel.add(createTitledScroll("Meaning *", meaningArea));
        textPanel.add(createTitledScroll("Example", exampleArea));

        // Buttons at the bottom right
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(Theme.label("* required", Theme.FONT_SMALL, Theme.TEXT_MUTED));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        content.add(fieldsPanel, BorderLayout.NORTH);
        content.add(textPanel, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void setupTextArea(JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.FONT_NORMAL);
        area.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    private void styleField(JTextField field) {
        field.setFont(Theme.FONT_NORMAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
    }

    /** A text area with a thin border and a small title, e.g. "Meaning *". */
    private JScrollPane createTitledScroll(String title, JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BORDER), title, 0, 0,
                Theme.FONT_SMALL.deriveFont(java.awt.Font.BOLD), Theme.PRIMARY));
        return scroll;
    }

    /** Puts the word's data into the form (empty form when adding). */
    private void fillForm(Word word, String lang) {
        directionBox.setSelectedIndex(Word.LANG_VI.equals(lang) ? 1 : 0);
        if (word != null) {
            wordField.setText(word.getWord());
            pronunciationField.setText(word.getPronunciation());
            typeBox.setSelectedItem(word.getWordType());
            meaningArea.setText(word.getMeaning());
            exampleArea.setText(word.getExample());
        }
    }

    // ---------- Save ----------

    private void save() {
        String lang = (directionBox.getSelectedIndex() == 0) ? Word.LANG_EN : Word.LANG_VI;
        Word word = new Word(wordField.getText(), pronunciationField.getText(), getTypeText(),
                meaningArea.getText(), exampleArea.getText(), lang);

        // 1. Check the input first (no database needed)
        try {
            word.validate();
        } catch (WordValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return; // keep the dialog open so the user can fix it
        }

        // 2. Save to the database
        try {
            if (editingWord == null) {
                wordDAO.insert(word);
            } else {
                word.setId(editingWord.getId());
                if (!wordDAO.update(word)) {
                    JOptionPane.showMessageDialog(this,
                            "This word no longer exists. It may have been deleted.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            savedWord = word;
            dispose(); // close the dialog
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Text of the word type box (the user may have typed it). */
    private String getTypeText() {
        Object item = typeBox.getEditor().getItem();
        return (item == null) ? "" : item.toString();
    }
}
