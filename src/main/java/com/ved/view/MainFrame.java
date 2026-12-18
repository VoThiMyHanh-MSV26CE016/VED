package com.ved.view;

import com.ved.dao.WordDAO;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Main window: search box, direction choice, result list and word details.
 */
public class MainFrame extends JFrame {

    private static final String[] DIRECTIONS = {
        "English to Vietnamese", "Vietnamese to English"
    };
    // Wait this long after the last key press before searching
    private static final int SEARCH_DELAY_MS = 300;

    private final WordDAO wordDAO = new WordDAO();

    // Top bar
    private final JComboBox<String> directionBox = new JComboBox<>(DIRECTIONS);
    private final JButton swapButton = new JButton("Swap");
    private final JTextField searchField = new JTextField(22);
    private final JButton searchButton = new JButton("Search");

    // Left: results
    private final DefaultListModel<Word> resultModel = new DefaultListModel<>();
    private final JList<Word> resultList = new JList<>(resultModel);

    // Center: details of the selected word
    private final JLabel wordLabel = new JLabel(" ");
    private final JLabel infoLabel = new JLabel(" ");
    private final JTextArea meaningArea = new JTextArea();
    private final JTextArea exampleArea = new JTextArea();

    // Bottom: status bar
    private final JLabel statusLabel = new JLabel(" ");

    private final Timer searchTimer;

    public MainFrame() {
        super("VED - English Vietnamese Dictionary");

        // One-shot timer: runs the search once, SEARCH_DELAY_MS after typing stops
        searchTimer = new Timer(SEARCH_DELAY_MS, e -> runSearch());
        searchTimer.setRepeats(false);

        buildLayout();
        addListeners();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 550);
        setMinimumSize(new Dimension(650, 400));
        setLocationRelativeTo(null); // center on screen
    }

    /** Shows the window, then loads the first words. */
    public void start() {
        setVisible(true);
        runSearch();
    }

    // ---------- Layout ----------

    private void buildLayout() {
        // NORTH: direction + search box (FlowLayout: left to right)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.add(new JLabel("Direction:"));
        topPanel.add(directionBox);
        topPanel.add(swapButton);
        topPanel.add(new JLabel("Word:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);

        // WEST: result list inside a scroll pane
        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(resultList);
        listScroll.setPreferredSize(new Dimension(220, 0));
        listScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        // CENTER: word details
        wordLabel.setFont(wordLabel.getFont().deriveFont(Font.BOLD, 26f));
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.ITALIC, 14f));
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.add(wordLabel);
        headerPanel.add(infoLabel);

        setupTextArea(meaningArea);
        setupTextArea(exampleArea);
        JPanel bodyPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        bodyPanel.add(createTitledScroll("Meaning", meaningArea));
        bodyPanel.add(createTitledScroll("Example", exampleArea));

        JPanel detailPanel = new JPanel(new BorderLayout(0, 8));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        detailPanel.add(headerPanel, BorderLayout.NORTH);
        detailPanel.add(bodyPanel, BorderLayout.CENTER);

        // SOUTH: status bar
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        // The frame uses BorderLayout (5 areas)
        add(topPanel, BorderLayout.NORTH);
        add(listScroll, BorderLayout.WEST);
        add(detailPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void setupTextArea(JTextArea area) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(15f));
    }

    private JScrollPane createTitledScroll(String title, JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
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

        // Changing the direction searches again
        directionBox.addActionListener(e -> runSearch());
        swapButton.addActionListener(e -> swapDirection());

        // Clicking a word in the list shows its details
        resultList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showWord(resultList.getSelectedValue());
            }
        });
    }

    // ---------- Actions ----------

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
    }

    /** Shows one word in the detail area. null clears the area. */
    private void showWord(Word w) {
        if (w == null) {
            wordLabel.setText(" ");
            infoLabel.setText(" ");
            meaningArea.setText("");
            exampleArea.setText("");
            return;
        }
        wordLabel.setText(w.getWord());
        infoLabel.setText(buildInfo(w));
        meaningArea.setText(w.getMeaning());
        meaningArea.setCaretPosition(0); // scroll to the top
        exampleArea.setText(w.getExample().isEmpty() ? "(no example)" : w.getExample());
        exampleArea.setCaretPosition(0);
    }

    /** Pronunciation and word type, for example: /bʊk/  (noun) */
    private String buildInfo(Word w) {
        String info = w.getPronunciation();
        if (!w.getWordType().isEmpty()) {
            info = info + "  (" + w.getWordType() + ")";
        }
        return info.trim().isEmpty() ? " " : info.trim();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}