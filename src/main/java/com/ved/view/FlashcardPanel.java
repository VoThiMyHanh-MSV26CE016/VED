package com.ved.view;

import com.ved.dao.FavoriteDAO;
import com.ved.dao.PetDAO;
import com.ved.dao.StudyDAO;
import com.ved.dao.WordDAO;
import com.ved.model.FlashcardQuestion;
import com.ved.model.Question;
import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Flashcards: the card shows a word, "Flip" shows its meaning,
 * then the user says "I know it" or "Not yet".
 */
public class FlashcardPanel extends JPanel {

    private static final int DECK_SIZE = 10;
    private static final String[] SOURCES = {"Random words", "My favorites"};

    private final User currentUser;
    private final WordDAO wordDAO = new WordDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final StudyDAO studyDAO = new StudyDAO();
    private final PetDAO petDAO = new PetDAO();

    private final List<Question> deck = new ArrayList<>();
    private int current;     // index of the card on screen
    private int knownCount;  // cards answered "I know it"
    private boolean flipped; // is the meaning visible?

    private final JComboBox<String> sourceBox = new JComboBox<>(SOURCES);
    private final RoundedButton newDeckButton = new RoundedButton("New deck", RoundedButton.FILLED);
    private final JLabel progressLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);

    private final JLabel frontLabel = centered(" ", Theme.FONT_WORD.deriveFont(44f), Theme.NAVY);
    private final JLabel infoLabel = centered(" ", Theme.FONT_NORMAL.deriveFont(Font.ITALIC, 16f),
            Theme.TEXT_MUTED);
    private final JLabel backLabel = centered(" ", Theme.FONT_NORMAL.deriveFont(22f), Theme.TEXT);

    private final RoundedButton flipButton = new RoundedButton("Flip", RoundedButton.OUTLINE);
    private final RoundedButton notYetButton = new RoundedButton("Not yet", RoundedButton.DANGER);
    private final RoundedButton knowButton = new RoundedButton("I know it", RoundedButton.SUCCESS);

    public FlashcardPanel(User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // NORTH: title + progress, source + New deck on the right
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(Theme.label("Flashcards", Theme.FONT_TITLE, Theme.NAVY));
        titlePanel.add(progressLabel);
        sourceBox.setFont(Theme.FONT_NORMAL);
        sourceBox.setBackground(Theme.CARD);
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlPanel.setOpaque(false);
        controlPanel.add(sourceBox);
        controlPanel.add(newDeckButton);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.CENTER);
        header.add(controlPanel, BorderLayout.EAST);

        // CENTER: the big card
        JPanel cardText = new JPanel(new GridLayout(3, 1, 0, 8));
        cardText.setOpaque(false);
        cardText.add(frontLabel);
        cardText.add(infoLabel);
        cardText.add(backLabel);
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 28);
        card.setBorder(BorderFactory.createEmptyBorder(90, 30, 90, 30));
        card.add(cardText, BorderLayout.CENTER);

        // SOUTH: answer buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(notYetButton);
        buttonPanel.add(flipButton);
        buttonPanel.add(knowButton);

        add(header, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        newDeckButton.addActionListener(e -> newDeck());
        flipButton.addActionListener(e -> flip());
        knowButton.addActionListener(e -> answer(FlashcardQuestion.KNOWN));
        notYetButton.addActionListener(e -> answer(FlashcardQuestion.NOT_YET));

        showStartScreen();
    }

    private static JLabel centered(String text, Font font, java.awt.Color color) {
        JLabel label = Theme.label(text, font, color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private void showStartScreen() {
        frontLabel.setText("Ready?");
        infoLabel.setText("Choose where the words come from, then press New deck.");
        backLabel.setText(" ");
        progressLabel.setText(DECK_SIZE + " cards per deck");
        setAnswerButtons(false, false);
    }

    /** Loads DECK_SIZE words and shows the first card. */
    private void newDeck() {
        List<Word> words;
        try {
            if (sourceBox.getSelectedIndex() == 0) {
                words = wordDAO.findRandomWords(DECK_SIZE);
            } else {
                words = favoriteDAO.findByUser(currentUser.getId());
                Collections.shuffle(words);
                if (words.size() > DECK_SIZE) {
                    words = words.subList(0, DECK_SIZE);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (words.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No words to study. Save some favorites first, or choose Random words.");
            return;
        }
        deck.clear();
        for (Word w : words) {
            deck.add(new FlashcardQuestion(w)); // a FlashcardQuestion IS-A Question
        }
        current = 0;
        knownCount = 0;
        showCard();
    }

    private void showCard() {
        Question q = deck.get(current);
        flipped = false;
        frontLabel.setText(q.getPrompt());
        infoLabel.setText(q.getWord().getPronunciation().isEmpty()
                ? " " : q.getWord().getPronunciation());
        backLabel.setText(" ");
        progressLabel.setText("Card " + (current + 1) + " / " + deck.size()
                + "   \u00b7   Known: " + knownCount);
        setAnswerButtons(true, false);
    }

    private void flip() {
        if (deck.isEmpty() || current >= deck.size()) {
            return;
        }
        flipped = !flipped;
        backLabel.setText(flipped ? deck.get(current).getCorrectAnswer() : " ");
        setAnswerButtons(true, flipped);
    }

    private void answer(String answer) {
        Question q = deck.get(current);
        boolean known = q.checkAnswer(answer);
        if (known) {
            knownCount++;
        }
        try {
            studyDAO.saveFlashcard(currentUser.getId(), q.getWord().getId(), known);
            studyDAO.logActivity(currentUser.getId());
            if (known) {
                petDAO.addExp(currentUser.getId(), q.getPoints()); // the pet grows
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        current++;
        if (current < deck.size()) {
            showCard();
        } else {
            showResult();
        }
    }

    private void showResult() {
        frontLabel.setText("Well done!");
        infoLabel.setText("You knew " + knownCount + " of " + deck.size() + " words.");
        backLabel.setText("Press New deck to study more.");
        progressLabel.setText("Deck finished");
        setAnswerButtons(false, false);
    }

    /** Flip works while a card is shown; the answer buttons only after flipping. */
    private void setAnswerButtons(boolean canFlip, boolean canAnswer) {
        flipButton.setEnabled(canFlip);
        knowButton.setEnabled(canAnswer);
        notYetButton.setEnabled(canAnswer);
    }
}
