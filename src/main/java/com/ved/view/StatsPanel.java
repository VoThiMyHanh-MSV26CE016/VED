package com.ved.view;

import com.ved.dao.StudyDAO;
import com.ved.model.User;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Statistics page: 4 numbers and a chart of the last 7 days.
 */
public class StatsPanel extends JPanel implements Refreshable {

    private final User currentUser;
    private final StudyDAO studyDAO = new StudyDAO();

    private final JLabel streakValue = bigNumber(Theme.ACCENT);
    private final JLabel lookedUpValue = bigNumber(Theme.PRIMARY);
    private final JLabel knownValue = bigNumber(Theme.SUCCESS);
    private final JLabel quizValue = bigNumber(Theme.CORAL);
    private final JLabel messageLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
    private final BarChart chart = new BarChart();

    public StatsPanel(User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(Theme.label("Statistics", Theme.FONT_TITLE, Theme.NAVY));
        titlePanel.add(messageLabel);

        // 4 small cards in one row
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(statCard("Day streak", streakValue));
        cards.add(statCard("Words looked up", lookedUpValue));
        cards.add(statCard("Words known", knownValue));
        cards.add(statCard("Quiz average", quizValue));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(titlePanel, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        RoundedPanel chartCard = new RoundedPanel(new BorderLayout(0, 10), 22);
        chartCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        chartCard.add(Theme.label("Activity in the last 7 days", Theme.FONT_BOLD, Theme.TEXT),
                BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(chartCard, BorderLayout.CENTER);
    }

    private static JLabel bigNumber(Color color) {
        return Theme.label("0", Theme.FONT_TITLE.deriveFont(32f), color);
    }

    private JPanel statCard(String title, JLabel value) {
        RoundedPanel card = new RoundedPanel(new GridLayout(2, 1), 22);
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.add(value);
        card.add(Theme.label(title, Theme.FONT_NORMAL, Theme.TEXT_MUTED));
        return card;
    }

    /** Reloads all numbers each time the page is opened. */
    @Override
    public void refresh() {
        int userId = currentUser.getId();
        try {
            int streak = studyDAO.getStreak(userId);
            streakValue.setText(streak + (streak == 1 ? " day" : " days"));
            lookedUpValue.setText(String.valueOf(studyDAO.countLookedUpWords(userId)));
            knownValue.setText(String.valueOf(studyDAO.countKnownWords(userId)));
            int quizzes = studyDAO.countQuizzes(userId);
            quizValue.setText(quizzes == 0 ? "-" : studyDAO.getQuizAveragePercent(userId) + "%");

            // Day names: Mon, Tue, ... and "Today" for the last bar
            String[] labels = new String[7];
            LocalDate today = LocalDate.now();
            for (int i = 0; i < 7; i++) {
                LocalDate day = today.minusDays(6 - i);
                labels[i] = (i == 6) ? "Today"
                        : day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            }
            chart.setData(studyDAO.getLast7Days(userId), labels);
            messageLabel.setText(quizzes + " quiz(zes) taken. Keep going!");
        } catch (SQLException ex) {
            messageLabel.setText(DBConnection.getFriendlyMessage(ex));
        }
    }
}
