package com.ved.view;

import com.ved.model.Word;
import com.ved.util.SpeechUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Card that shows one word: the word, pronunciation, type, meaning and example.
 * English words have a Listen button that reads the word aloud.
 * Used by the Dictionary, Favorites and History pages, so the code is written once.
 */
public class WordDetailPanel extends RoundedPanel {

    private final JLabel wordLabel = Theme.label(" ", Theme.FONT_WORD, Theme.NAVY);
    private final JLabel infoLabel = Theme.label(" ",
            Theme.FONT_NORMAL.deriveFont(Font.ITALIC, 15f), Theme.TEXT_MUTED);
    private final JTextArea meaningArea = new JTextArea();
    private final JTextArea exampleArea = new JTextArea();
    private final RoundedButton listenButton = new RoundedButton("Listen", RoundedButton.OUTLINE);
    private final JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final String emptyText;
    private Word word; // the word on screen, or null

    /** emptyText: shown when no word is selected, e.g. "Select a word to see its meaning." */
    public WordDetailPanel(String emptyText) {
        super(new BorderLayout(0, 12), 22);
        this.emptyText = emptyText;
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel headPanel = new JPanel(new GridLayout(2, 1));
        headPanel.setOpaque(false);
        listenButton.setIcon(new LineIcon(LineIcon.SPEAKER, 16, Theme.PRIMARY));
        listenButton.setToolTipText("Hear how the word is pronounced");
        listenButton.addActionListener(e -> speak());
        JPanel wordRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wordRow.setOpaque(false);
        wordRow.add(wordLabel);
        wordRow.add(javax.swing.Box.createHorizontalStrut(14));
        wordRow.add(listenButton);
        headPanel.add(wordRow);
        headPanel.add(infoLabel);
        actionPanel.setOpaque(false);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(headPanel, BorderLayout.CENTER);
        topPanel.add(actionPanel, BorderLayout.EAST);

        setupTextArea(meaningArea, Theme.FONT_NORMAL.deriveFont(17f), Theme.TEXT);
        setupTextArea(exampleArea, Theme.FONT_NORMAL.deriveFont(Font.ITALIC, 15f), Theme.TEXT_MUTED);
        // Meaning gets more space than the example (BorderLayout instead of GridLayout)
        JPanel exampleSection = createSection("EXAMPLE", exampleArea);
        exampleSection.setPreferredSize(new java.awt.Dimension(0, 80));
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 12));
        bodyPanel.setOpaque(false);
        bodyPanel.add(createSection("MEANING", meaningArea), BorderLayout.CENTER);
        bodyPanel.add(exampleSection, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(bodyPanel, BorderLayout.CENTER);
        showWord(null);
    }

    /** Panel at the top right of the card, for buttons such as Save or Remove. */
    public JPanel getActionPanel() {
        return actionPanel;
    }

    /** Puts a component (e.g. admin buttons) at the bottom of the card. */
    public void setBottom(JComponent component) {
        add(component, BorderLayout.SOUTH);
    }

    public Word getWord() {
        return word;
    }

    /** Shows one word. null shows the empty text. */
    public void showWord(Word w) {
        this.word = w;
        if (w == null) {
            wordLabel.setText(" ");
            infoLabel.setText(emptyText);
            meaningArea.setText("");
            exampleArea.setText("");
            listenButton.setVisible(false);
            return;
        }
        // Only English words can be read aloud (the Windows voice used is English)
        listenButton.setVisible(w.isEnglish() && SpeechUtil.isSupported());
        wordLabel.setText(w.getWord());
        infoLabel.setText(buildInfo(w));
        meaningArea.setText(w.getMeaning());
        meaningArea.setCaretPosition(0); // scroll to the top
        exampleArea.setText(w.getExample().isEmpty() ? "(no example)" : w.getExample());
        exampleArea.setCaretPosition(0);
    }

    /** Reads the English word aloud. Starting PowerShell may fail, so it is in try-catch. */
    private void speak() {
        if (word == null) {
            return;
        }
        try {
            SpeechUtil.speak(word.getWord());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot play the pronunciation. Windows PowerShell could not be started.",
                    "Pronunciation", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Direction, pronunciation and word type, for example: EN  ·  /buk/  ·  noun */
    private String buildInfo(Word w) {
        StringBuilder sb = new StringBuilder(w.isEnglish() ? "English" : "Vietnamese");
        if (!w.getPronunciation().isEmpty()) {
            sb.append("   \u00b7   ").append(w.getPronunciation());
        }
        if (!w.getWordType().isEmpty()) {
            sb.append("   \u00b7   ").append(w.getWordType());
        }
        return sb.toString();
    }

    private void setupTextArea(JTextArea area, Font font, Color color) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font);
        area.setForeground(color);
        area.setBorder(null);
    }

    /** A small blue title ("MEANING") above a scrollable text area. */
    private JPanel createSection(String title, JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(null);
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setOpaque(false);
        section.add(Theme.label(title, Theme.FONT_SMALL.deriveFont(Font.BOLD), Theme.PRIMARY),
                BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }
}
