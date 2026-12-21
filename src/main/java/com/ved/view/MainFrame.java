package com.ved.view;

import com.ved.dao.StudyDAO;
import com.ved.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Main window after login: header on top, menu on the left,
 * and one page at a time on the right (CardLayout).
 */
public class MainFrame extends JFrame {

    // Menu names, also used as page names in the CardLayout
    private static final String[] PAGES = {
        "Dictionary", "Favorites", "History", "Flashcards",
        "Quiz", "Statistics", "My Pet", "Account"
    };
    private static final int[] ICONS = {
        LineIcon.BOOK, LineIcon.STAR, LineIcon.CLOCK, LineIcon.CARDS,
        LineIcon.QUIZ, LineIcon.CHART, LineIcon.PAW, LineIcon.USER
    };

    private final User currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pagePanel = new JPanel(cardLayout);
    private final NavButton[] navButtons = new NavButton[PAGES.length];
    private final RoundedButton logoutButton = new RoundedButton("Log out", RoundedButton.OUTLINE);
    private final DictionaryPanel dictionaryPanel;
    private final StudyDAO studyDAO = new StudyDAO();
    private final JLabel streakLabel = Theme.label(" ", Theme.FONT_BOLD, new Color(0xB26A00));
    private final RoundedPanel streakChip = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 8, 4), 20);
    private final JPanel[] pages = new JPanel[PAGES.length];

    public MainFrame(User currentUser) {
        super("VED - English Vietnamese Dictionary");
        this.currentUser = currentUser;
        this.dictionaryPanel = new DictionaryPanel(this, currentUser);

        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildMenu(), BorderLayout.WEST);
        add(buildPages(), BorderLayout.CENTER);

        logoutButton.addActionListener(e -> logout());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
    }

    /** Shows the window, opens the Dictionary page and loads the first words. */
    public void start() {
        setVisible(true);
        showPage(0);
        dictionaryPanel.loadFirstWords();
    }

    // ---------- Layout ----------

    private JPanel buildHeader() {
        // Left: logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logoPanel.setOpaque(false);
        logoPanel.add(new JLabel(new LineIcon(LineIcon.BOOK, 30, Theme.NAVY)));
        logoPanel.add(Theme.label("VED", Theme.FONT_TITLE.deriveFont(26f), Theme.NAVY));
        logoPanel.add(Theme.label("English - Vietnamese Dictionary", Theme.FONT_SMALL, Theme.TEXT_MUTED));

        // Right: who is logged in (+ ADMIN badge for admins)
        RoundedPanel userChip = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 6, 4), 20);
        userChip.setBackground(Theme.PRIMARY_LIGHT);
        userChip.add(new JLabel(new LineIcon(LineIcon.USER, 18, Theme.PRIMARY_DARK)));
        userChip.add(Theme.label(currentUser.getUsername(), Theme.FONT_BOLD, Theme.PRIMARY_DARK));
        if (currentUser.isAdmin()) {
            userChip.add(Theme.label("ADMIN", Theme.FONT_SMALL.deriveFont(Font.BOLD), Theme.ACCENT));
        }
        // Streak chip: how many days in a row the user has studied
        streakChip.setBackground(new Color(0xFFF3D6));
        streakChip.add(streakLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(streakChip);
        rightPanel.add(userChip);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), // line under the header
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        header.add(logoPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMenu() {
        JPanel items = new JPanel(new GridLayout(0, 1, 0, 4));
        items.setOpaque(false);
        for (int i = 0; i < PAGES.length; i++) {
            final int index = i; // a lambda can only use final (or effectively final) variables
            navButtons[i] = new NavButton(PAGES[i], ICONS[i]);
            navButtons[i].addActionListener(e -> showPage(index));
            items.add(navButtons[i]);
        }

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Theme.CARD);
        menu.setPreferredSize(new Dimension(190, 0));
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER), // line on the right
                BorderFactory.createEmptyBorder(12, 10, 14, 10)));
        menu.add(items, BorderLayout.NORTH);
        menu.add(logoutButton, BorderLayout.SOUTH);
        return menu;
    }

    private JPanel buildPages() {
        pagePanel.setOpaque(false);
        pages[0] = dictionaryPanel;
        pages[1] = new FavoritesPanel(currentUser);
        pages[2] = new HistoryPanel(currentUser);
        pages[3] = new FlashcardPanel(currentUser);
        pages[4] = new QuizPanel(currentUser);
        pages[5] = new StatsPanel(currentUser);
        // Pages that are not built yet
        for (int i = 6; i < PAGES.length; i++) {
            pages[i] = new ComingSoonPanel(PAGES[i], ICONS[i]);
        }
        for (int i = 0; i < PAGES.length; i++) {
            pagePanel.add(pages[i], PAGES[i]);
        }
        return pagePanel;
    }

    // ---------- Actions ----------

    /** Shows page number "index" and highlights its menu item. */
    private void showPage(int index) {
        // Pages that show data from the database reload it each time they are opened
        if (pages[index] instanceof Refreshable) {
            ((Refreshable) pages[index]).refresh();
        }
        cardLayout.show(pagePanel, PAGES[index]);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setActive(i == index);
        }
        updateStreak();
    }

    /** Shows "N-day streak" in the header, or hides it when there is no streak. */
    private void updateStreak() {
        try {
            int streak = studyDAO.getStreak(currentUser.getId());
            streakLabel.setText(streak + "-day streak");
            streakChip.setVisible(streak > 0);
        } catch (SQLException ex) {
            streakChip.setVisible(false); // not important enough for an error message
        }
    }

    private void logout() {
        dispose();                        // close this window
        new LoginFrame().setVisible(true); // back to the login window
    }
}
