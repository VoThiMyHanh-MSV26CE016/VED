package com.ved.view;

import com.ved.dao.FavoriteDAO;
import com.ved.dao.HistoryDAO;
import com.ved.dao.PetDAO;
import com.ved.dao.StudyDAO;
import com.ved.dao.WordDAO;
import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Dictionary page: search box, direction choice, result list and word details.
 * Every user can Save a word to Favorites; each opened word goes into History.
 * Admins also get Add / Edit / Delete buttons.
 * (This is the old MainFrame of Day 4-5, moved into a JPanel and styled.)
 */
public class DictionaryPanel extends JPanel implements Refreshable {

    private static final String[] DIRECTIONS = {
        "English to Vietnamese", "Vietnamese to English"
    };
    // Wait this long after the last key press before searching
    private static final int SEARCH_DELAY_MS = 300;

    private final JFrame owner;     // the main window, used as parent of dialogs
    private final User currentUser;
    private final WordDAO wordDAO = new WordDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final StudyDAO studyDAO = new StudyDAO();
    private final PetDAO petDAO = new PetDAO();
    private static final int LOOKUP_POINTS = 1;

    // Top: direction + search
    private final JComboBox<String> directionBox = new JComboBox<>(DIRECTIONS);
    private final RoundedButton swapButton = new RoundedButton("Swap", RoundedButton.OUTLINE);
    private final JTextField searchField = new JTextField();
    private final RoundedButton searchButton = new RoundedButton("Search", RoundedButton.FILLED);

    // Left: results
    private final DefaultListModel<Word> resultModel = new DefaultListModel<>();
    private final JList<Word> resultList = new JList<>(resultModel);
    private final JLabel resultTitle = Theme.label("Results", Theme.FONT_BOLD, Theme.TEXT_MUTED);

    // Right: details of the selected word, with a Save (favorite) button
    private final WordDetailPanel detailPanel =
            new WordDetailPanel("Select a word to see its meaning.");
    private final RoundedButton saveButton = new RoundedButton("Save", RoundedButton.OUTLINE);

    // Word of the day (under the search bar)
    private final JLabel wordOfDayLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT);
    private final JButton wordOfDayButton = Theme.linkButton("Open");
    private Word wordOfDay;

    // Admin only
    private final RoundedButton addButton = new RoundedButton("Add", RoundedButton.FILLED);
    private final RoundedButton editButton = new RoundedButton("Edit", RoundedButton.OUTLINE);
    private final RoundedButton deleteButton = new RoundedButton("Delete", RoundedButton.DANGER);

    // Bottom: status line
    private final JLabel statusLabel = Theme.label(" ", Theme.FONT_SMALL, Theme.TEXT_MUTED);

    private final Timer searchTimer;

    public DictionaryPanel(JFrame owner, User currentUser) {
        super(new BorderLayout(14, 14));
        this.owner = owner;
        this.currentUser = currentUser;

        // One-shot timer: runs the search once, SEARCH_DELAY_MS after typing stops
        searchTimer = new Timer(SEARCH_DELAY_MS, e -> runSearch());
        searchTimer.setRepeats(false);

        buildLayout();
        addListeners();
    }

    // ---------- Layout ----------

    private void buildLayout() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));

        // NORTH: direction + Swap | search box | Search
        directionBox.setFont(Theme.FONT_NORMAL);
        directionBox.setBackground(Theme.CARD);
        JPanel directionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        directionPanel.setOpaque(false);
        directionPanel.add(directionBox);
        directionPanel.add(swapButton);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(directionPanel, BorderLayout.WEST);
        searchPanel.add(new InputField(searchField, "Type a word...", LineIcon.BOOK), BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // WEST: result list in a rounded card
        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.setFont(Theme.FONT_NORMAL.deriveFont(15f));
        resultList.setFixedCellHeight(34);
        resultList.setSelectionBackground(Theme.PRIMARY_LIGHT);
        resultList.setSelectionForeground(Theme.PRIMARY_DARK);
        resultList.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        JScrollPane listScroll = new JScrollPane(resultList);
        listScroll.setBorder(null);
        listScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        RoundedPanel listCard = new RoundedPanel(new BorderLayout(0, 10), 22);
        listCard.setBorder(BorderFactory.createEmptyBorder(14, 12, 12, 12));
        listCard.setPreferredSize(new Dimension(260, 0));
        listCard.add(resultTitle, BorderLayout.NORTH);
        listCard.add(listScroll, BorderLayout.CENTER);

        // CENTER: word details, Save button at the top right
        saveButton.setIcon(new LineIcon(LineIcon.STAR, 16, Theme.ACCENT));
        detailPanel.getActionPanel().add(saveButton);

        // Add / Edit / Delete only exist for admins
        if (currentUser.isAdmin()) {
            JPanel adminPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            adminPanel.setOpaque(false);
            adminPanel.add(addButton);
            adminPanel.add(editButton);
            adminPanel.add(deleteButton);
            detailPanel.setBottom(adminPanel);
        }

        // Word of the day: a cream strip under the search bar
        RoundedPanel wordOfDayPanel = new RoundedPanel(new BorderLayout(12, 0), 16);
        wordOfDayPanel.setBackground(new Color(0xFFF6E0));
        wordOfDayPanel.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));
        wordOfDayPanel.add(Theme.label("WORD OF THE DAY", Theme.FONT_SMALL.deriveFont(Font.BOLD),
                new Color(0xB26A00)), BorderLayout.WEST);
        wordOfDayPanel.add(wordOfDayLabel, BorderLayout.CENTER);
        wordOfDayPanel.add(wordOfDayButton, BorderLayout.EAST);

        JPanel northPanel = new JPanel(new BorderLayout(0, 12));
        northPanel.setOpaque(false);
        northPanel.add(searchPanel, BorderLayout.NORTH);
        northPanel.add(wordOfDayPanel, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);
        add(listCard, BorderLayout.WEST);
        add(detailPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    // ---------- Events ----------

    private void addListeners() {
        // Typing in the search box: restart the timer on every change
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchTimer.restart();
            }
        });

        // Enter key or Search button: search now and open the first result
        searchField.addActionListener(e -> searchAndSelectFirst());
        searchButton.addActionListener(e -> searchAndSelectFirst());

        directionBox.addActionListener(e -> runSearch());
        swapButton.addActionListener(e -> swapDirection());

        resultList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Word selected = resultList.getSelectedValue();
                showWord(selected);
                saveToHistory(selected);
                updateButtons();
            }
        });

        saveButton.addActionListener(e -> toggleFavorite());
        wordOfDayButton.addActionListener(e -> {
            if (wordOfDay != null) {
                showSavedWord(wordOfDay);
            }
        });

        addButton.addActionListener(e -> addWord());
        editButton.addActionListener(e -> editSelectedWord());
        deleteButton.addActionListener(e -> deleteSelectedWord());
    }

    // ---------- Actions ----------

    /** Loads the first words and the word of the day. Called once the window is visible. */
    public void loadFirstWords() {
        runSearch();
        loadWordOfTheDay();
        searchField.requestFocusInWindow();
    }

    /** Called each time the page is opened: a word may have been removed from Favorites. */
    @Override
    public void refresh() {
        updateSaveButton();
    }

    private void loadWordOfTheDay() {
        try {
            wordOfDay = wordDAO.findWordOfTheDay(LocalDate.now());
        } catch (SQLException ex) {
            wordOfDay = null; // not important: just hide it
        }
        if (wordOfDay == null) {
            wordOfDayLabel.setText("No word yet.");
            wordOfDayButton.setVisible(false);
        } else {
            wordOfDayLabel.setText(wordOfDay.getWord() + "   -   " + wordOfDay.getShortMeaning());
            wordOfDayButton.setVisible(true);
        }
    }

    /** Remembers that the user opened this word. History is not important enough for a popup. */
    private void saveToHistory(Word w) {
        if (w == null) {
            return;
        }
        try {
            historyDAO.add(currentUser.getId(), w.getId());
            studyDAO.logActivity(currentUser.getId()); // looking up a word counts as studying
            petDAO.addExp(currentUser.getId(), LOOKUP_POINTS);
        } catch (SQLException ex) {
            statusLabel.setText("Could not save history: " + DBConnection.getFriendlyMessage(ex));
        }
    }

    /** Save adds the word to Favorites; pressing again (Saved) removes it. */
    private void toggleFavorite() {
        Word w = detailPanel.getWord();
        if (w == null) {
            return;
        }
        try {
            if (favoriteDAO.isFavorite(currentUser.getId(), w.getId())) {
                favoriteDAO.remove(currentUser.getId(), w.getId());
                statusLabel.setText("Removed \"" + w.getWord() + "\" from Favorites.");
            } else {
                favoriteDAO.add(currentUser.getId(), w.getId());
                statusLabel.setText("Saved \"" + w.getWord() + "\" to Favorites.");
            }
            updateSaveButton();
        } catch (SQLException ex) {
            showError(DBConnection.getFriendlyMessage(ex));
        }
    }

    /** "Save" or "Saved", depending on whether the word is a favorite. */
    private void updateSaveButton() {
        Word w = detailPanel.getWord();
        saveButton.setVisible(w != null);
        if (w == null) {
            return;
        }
        try {
            boolean saved = favoriteDAO.isFavorite(currentUser.getId(), w.getId());
            saveButton.setText(saved ? "Saved" : "Save");
        } catch (SQLException ex) {
            saveButton.setText("Save");
        }
    }

    /** "en" or "vi", depending on the selected direction. */
    private String getSelectedLang() {
        return (directionBox.getSelectedIndex() == 0) ? Word.LANG_EN : Word.LANG_VI;
    }

    private void swapDirection() {
        int next = (directionBox.getSelectedIndex() == 0) ? 1 : 0;
        directionBox.setSelectedIndex(next); // this also triggers a new search
    }

    private void searchAndSelectFirst() {
        searchTimer.stop();
        runSearch();
        if (!resultModel.isEmpty()) {
            resultList.setSelectedIndex(0);
        }
    }

    private void runSearch() {
        String keyword = searchField.getText().trim();
        try {
            List<Word> words = wordDAO.searchByPrefix(keyword, getSelectedLang());
            resultModel.clear();
            for (Word w : words) {
                resultModel.addElement(w);
            }
            showWord(null);
            resultTitle.setText("Results (" + words.size() + ")");

            if (words.isEmpty()) {
                statusLabel.setText("No words found for \"" + keyword + "\".");
            } else if (words.size() == WordDAO.DEFAULT_LIMIT) {
                statusLabel.setText("Showing the first " + WordDAO.DEFAULT_LIMIT
                        + " results. Type more letters to narrow down.");
            } else {
                statusLabel.setText(words.size() + " result(s).");
            }
        } catch (SQLException ex) {
            resultModel.clear();
            showWord(null);
            showError(DBConnection.getFriendlyMessage(ex));
        }
        updateButtons();
    }

    /** Edit and Delete only work when a word is selected. */
    private void updateButtons() {
        boolean hasSelection = (resultList.getSelectedValue() != null);
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    /** Second check: even if a button were shown by mistake, normal users cannot change words. */
    private boolean checkAdmin() {
        if (!currentUser.isAdmin()) {
            JOptionPane.showMessageDialog(owner, "Only an admin can change dictionary words.");
            return false;
        }
        return true;
    }

    private void addWord() {
        if (!checkAdmin()) {
            return;
        }
        WordDialog dialog = new WordDialog(owner, getSelectedLang());
        dialog.setVisible(true); // modal: the code waits here until the dialog closes
        Word saved = dialog.getSavedWord();
        if (saved != null) {
            showSavedWord(saved);
            statusLabel.setText("Added \"" + saved.getWord() + "\".");
        }
    }

    private void editSelectedWord() {
        if (!checkAdmin()) {
            return;
        }
        Word selected = resultList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(owner, "Please select a word first.");
            return;
        }
        WordDialog dialog = new WordDialog(owner, selected);
        dialog.setVisible(true);
        Word saved = dialog.getSavedWord();
        if (saved != null) {
            showSavedWord(saved);
            statusLabel.setText("Saved \"" + saved.getWord() + "\".");
        }
    }

    private void deleteSelectedWord() {
        if (!checkAdmin()) {
            return;
        }
        Word selected = resultList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(owner, "Please select a word first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(owner,
                "Delete \"" + selected.getWord() + "\"?\nThis cannot be undone.",
                "Delete Word", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean deleted = wordDAO.delete(selected.getId());
            runSearch();
            statusLabel.setText(deleted
                    ? "Deleted \"" + selected.getWord() + "\"."
                    : "This word was already deleted.");
        } catch (SQLException ex) {
            showError(DBConnection.getFriendlyMessage(ex));
        }
    }

    /** After saving: switch to the word's direction, search it and select it. */
    private void showSavedWord(Word word) {
        directionBox.setSelectedIndex(word.isEnglish() ? 0 : 1);
        searchField.setText(word.getWord());
        searchTimer.stop(); // search now, not 300 ms later
        runSearch();
        for (int i = 0; i < resultModel.size(); i++) {
            if (resultModel.getElementAt(i).getId() == word.getId()) {
                resultList.setSelectedIndex(i);
                resultList.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    /** Shows one word in the detail card (null clears it) and updates the Save button. */
    private void showWord(Word w) {
        detailPanel.showWord(w);
        updateSaveButton();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(owner, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
