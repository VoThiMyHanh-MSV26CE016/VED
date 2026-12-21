package com.ved.view;

import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * A page with a list of words on the left and the selected word on the right.
 * Favorites and History both extend this class and only say where the words come from
 * (Ch.8: abstract class + inheritance).
 */
public abstract class WordListPage extends JPanel implements Refreshable {

    protected final User currentUser;
    protected final DefaultListModel<Word> listModel = new DefaultListModel<>();
    protected final JList<Word> wordList = new JList<>(listModel);
    protected final WordDetailPanel detailPanel;
    protected final JPanel topActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JLabel countLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
    private final String emptyListText;

    protected WordListPage(String title, String emptyListText, User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        this.emptyListText = emptyListText;
        this.detailPanel = new WordDetailPanel("Select a word on the left.");
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // NORTH: page title + number of words, buttons on the right
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(Theme.label(title, Theme.FONT_TITLE, Theme.NAVY));
        titlePanel.add(countLabel);
        topActionPanel.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.CENTER);
        header.add(topActionPanel, BorderLayout.EAST);

        // WEST: the list
        wordList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        wordList.setFont(Theme.FONT_NORMAL.deriveFont(15f));
        wordList.setFixedCellHeight(34);
        wordList.setSelectionBackground(Theme.PRIMARY_LIGHT);
        wordList.setSelectionForeground(Theme.PRIMARY_DARK);
        wordList.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        JScrollPane scroll = new JScrollPane(wordList);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        RoundedPanel listCard = new RoundedPanel(new BorderLayout(), 22);
        listCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        listCard.setPreferredSize(new Dimension(260, 0));
        listCard.add(scroll, BorderLayout.CENTER);

        wordList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                detailPanel.showWord(wordList.getSelectedValue());
                onSelectionChanged();
            }
        });

        add(header, BorderLayout.NORTH);
        add(listCard, BorderLayout.WEST);
        add(detailPanel, BorderLayout.CENTER);
    }

    /** Where the words come from: each subclass must say it. */
    protected abstract List<Word> loadWords() throws SQLException;

    /** Called when the selected word changes. Subclasses may override it. */
    protected void onSelectionChanged() {
        // nothing by default
    }

    /** Reloads the list from the database (called each time the page is opened). */
    @Override
    public void refresh() {
        try {
            List<Word> words = loadWords();
            listModel.clear();
            for (Word w : words) {
                listModel.addElement(w);
            }
            countLabel.setText(words.isEmpty() ? emptyListText : words.size() + " word(s)");
            if (!words.isEmpty()) {
                wordList.setSelectedIndex(0);
            } else {
                detailPanel.showWord(null);
            }
        } catch (SQLException ex) {
            listModel.clear();
            countLabel.setText(DBConnection.getFriendlyMessage(ex));
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        onSelectionChanged();
    }

    protected Word getSelectedWord() {
        return wordList.getSelectedValue();
    }
}
