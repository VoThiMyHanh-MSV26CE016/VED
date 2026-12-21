package com.ved.view;

import com.ved.dao.FavoriteDAO;
import com.ved.dao.PetDAO;
import com.ved.dao.StudyDAO;
import com.ved.dao.WordDAO;
import com.ved.model.MultipleChoiceQuestion;
import com.ved.model.Question;
import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
 * Quiz: 10 questions "What does X mean?" with 4 answers each.
 */
public class QuizPanel extends JPanel {

    private static final int QUIZ_SIZE = 10;
    private static final String[] SOURCES = {"Random words", "My favorites (English)"};

    private final User currentUser;
    private final WordDAO wordDAO = new WordDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final StudyDAO studyDAO = new StudyDAO();
    private final PetDAO petDAO = new PetDAO();

    private final List<MultipleChoiceQuestion> questions = new ArrayList<>();
    private int current;
    private int score;
    private boolean answered; // true after the user clicked an answer of this question

    private final JComboBox<String> sourceBox = new JComboBox<>(SOURCES);
    private final RoundedButton newQuizButton = new RoundedButton("New quiz", RoundedButton.FILLED);
    private final JLabel progressLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
    private final JLabel promptLabel = Theme.label(" ", Theme.FONT_TITLE.deriveFont(28f), Theme.NAVY);
    private final JLabel feedbackLabel = Theme.label(" ", Theme.FONT_BOLD.deriveFont(16f), Theme.TEXT);
    private final RoundedButton[] optionButtons = new RoundedButton[4];
    private final RoundedButton nextButton = new RoundedButton("Next", RoundedButton.FILLED);

    public QuizPanel(User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(Theme.label("Quiz", Theme.FONT_TITLE, Theme.NAVY));
        titlePanel.add(progressLabel);
        sourceBox.setFont(Theme.FONT_NORMAL);
        sourceBox.setBackground(Theme.CARD);
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlPanel.setOpaque(false);
        controlPanel.add(sourceBox);
        controlPanel.add(newQuizButton);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.CENTER);
        header.add(controlPanel, BorderLayout.EAST);

        // Card: question on top, 4 answers in a 2 x 2 grid, feedback + Next at the bottom
        promptLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel optionPanel = new JPanel(new GridLayout(2, 2, 14, 14));
        optionPanel.setOpaque(false);
        for (int i = 0; i < optionButtons.length; i++) {
            final int index = i;
            optionButtons[i] = new RoundedButton(" ", RoundedButton.OUTLINE);
            optionButtons[i].setFont(Theme.FONT_NORMAL.deriveFont(16f));
            optionButtons[i].addActionListener(e -> choose(index));
            optionPanel.add(optionButtons[i]);
        }
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(feedbackLabel, BorderLayout.CENTER);
        bottomPanel.add(nextButton, BorderLayout.EAST);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 30), 28);
        card.setBorder(BorderFactory.createEmptyBorder(50, 40, 30, 40));
        card.add(promptLabel, BorderLayout.NORTH);
        card.add(optionPanel, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        newQuizButton.addActionListener(e -> newQuiz());
        nextButton.addActionListener(e -> next());
        showStartScreen();
    }

    private void showStartScreen() {
        promptLabel.setText("Test yourself!");
        progressLabel.setText(QUIZ_SIZE + " questions, 4 answers each");
        feedbackLabel.setText("Choose where the words come from, then press New quiz.");
        for (RoundedButton b : optionButtons) {
            b.setText(" ");
            b.setEnabled(false);
        }
        nextButton.setVisible(false);
    }

    private void newQuiz() {
        List<Word> words;
        List<Word> others; // their meanings become the wrong answers
        try {
            if (sourceBox.getSelectedIndex() == 0) {
                words = wordDAO.findRandomWords(QUIZ_SIZE);
            } else {
                words = new ArrayList<>();
                for (Word w : favoriteDAO.findByUser(currentUser.getId())) {
                    if (w.isEnglish()) {
                        words.add(w);
                    }
                }
                Collections.shuffle(words);
                if (words.size() > QUIZ_SIZE) {
                    words = words.subList(0, QUIZ_SIZE);
                }
            }
            others = wordDAO.findRandomWords(60);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (words.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No English favorite words yet. Save some, or choose Random words.");
            return;
        }

        questions.clear();
        for (Word w : words) {
            List<String> wrong = new ArrayList<>();
            Collections.shuffle(others);
            for (Word o : others) {
                if (o.getId() != w.getId() && wrong.size() < 6) {
                    wrong.add(o.getShortMeaning());
                }
            }
            questions.add(new MultipleChoiceQuestion(w, wrong));
        }
        current = 0;
        score = 0;
        showQuestion();
    }

    private void showQuestion() {
        MultipleChoiceQuestion q = questions.get(current);
        promptLabel.setText(q.getPrompt());
        progressLabel.setText("Question " + (current + 1) + " / " + questions.size()
                + "   \u00b7   Score: " + score);
        List<String> options = q.getOptions();
        for (int i = 0; i < optionButtons.length; i++) {
            boolean used = i < options.size();
            optionButtons[i].setText(used ? options.get(i) : " ");
            optionButtons[i].setStyle(RoundedButton.OUTLINE);
            optionButtons[i].setEnabled(used);
        }
        feedbackLabel.setText(" ");
        nextButton.setVisible(false);
        answered = false;
    }

    /** The user clicked answer number "index". */
    private void choose(int index) {
        if (answered) {
            return; // only the first click counts
        }
        answered = true;
        Question q = questions.get(current); // used through the parent type: polymorphism
        String chosen = optionButtons[index].getText();
        boolean right = q.checkAnswer(chosen);
        if (right) {
            score++;
            feedbackLabel.setForeground(Theme.SUCCESS);
            feedbackLabel.setText("Correct! +" + q.getPoints() + " points");
        } else {
            optionButtons[index].setStyle(RoundedButton.DANGER);
            feedbackLabel.setForeground(Theme.DANGER);
            feedbackLabel.setText("Not quite. The answer is: " + q.getCorrectAnswer());
        }
        // Show the right answer in green
        for (RoundedButton b : optionButtons) {
            if (b.getText().equals(q.getCorrectAnswer())) {
                b.setStyle(RoundedButton.SUCCESS);
            }
        }
        try {
            studyDAO.logActivity(currentUser.getId());
            if (right) {
                petDAO.addExp(currentUser.getId(), q.getPoints()); // the pet grows
            }
        } catch (SQLException ex) {
            feedbackLabel.setText(DBConnection.getFriendlyMessage(ex));
        }
        nextButton.setText(current + 1 < questions.size() ? "Next" : "See result");
        nextButton.setVisible(true);
        progressLabel.setText("Question " + (current + 1) + " / " + questions.size()
                + "   \u00b7   Score: " + score);
    }

    private void next() {
        current++;
        if (current < questions.size()) {
            showQuestion();
            return;
        }
        // Finished: save the result
        try {
            studyDAO.saveQuizResult(currentUser.getId(), score, questions.size());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        promptLabel.setText("Your score: " + score + " / " + questions.size());
        progressLabel.setText("Quiz finished");
        feedbackLabel.setForeground(Theme.TEXT);
        feedbackLabel.setText(score * 2 >= questions.size()
                ? "Great job! Press New quiz to play again." : "Keep practising! Press New quiz.");
        for (RoundedButton b : optionButtons) {
            b.setText(" ");
            b.setStyle(RoundedButton.OUTLINE);
            b.setEnabled(false);
        }
        nextButton.setVisible(false);
    }
}
