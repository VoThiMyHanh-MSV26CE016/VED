package com.ved.view;

import com.ved.dao.PetDAO;
import com.ved.model.Pet;
import com.ved.model.PetMood;
import com.ved.model.PetType;
import com.ved.model.User;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

/**
 * My Pet page: the pet grows when the user studies and gets sad when the user does not.
 */
public class PetPanel extends JPanel implements Refreshable {

    private final User currentUser;
    private final PetDAO petDAO = new PetDAO();
    private Pet pet;

    private final PetDrawing drawing = new PetDrawing();
    private final JLabel nameLabel = Theme.label(" ", Theme.FONT_TITLE.deriveFont(28f), Theme.NAVY);
    private final JLabel moodLabel = Theme.label(" ", Theme.FONT_BOLD.deriveFont(16f), Theme.ACCENT);
    private final JLabel messageLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
    private final JLabel levelLabel = Theme.label(" ", Theme.FONT_BOLD, Theme.TEXT);
    private final JProgressBar expBar = new JProgressBar(0, Pet.EXP_PER_LEVEL);
    private final JProgressBar happyBar = new JProgressBar(0, 100);
    private final RoundedButton renameButton = new RoundedButton("Rename", RoundedButton.OUTLINE);
    private final JComboBox<PetType> typeBox = new JComboBox<>(PetType.values());
    private boolean loading; // true while refresh() fills the combo box, so it does not save

    public PetPanel(User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(Theme.label("My Pet", Theme.FONT_TITLE, Theme.NAVY));
        header.add(Theme.label("Study every day to keep your pet happy.",
                Theme.FONT_NORMAL, Theme.TEXT_MUTED));

        // Left: the drawing. Right: name, mood, bars, rules
        styleBar(expBar, Theme.PRIMARY);
        styleBar(happyBar, Theme.ACCENT);
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        namePanel.setOpaque(false);
        namePanel.add(nameLabel);
        namePanel.add(renameButton);
        typeBox.setFont(Theme.FONT_NORMAL);
        typeBox.setBackground(Theme.CARD);
        typeBox.setMaximumRowCount(PetType.values().length); // show all 12 animals without scrolling
        namePanel.add(Theme.label("Animal:", Theme.FONT_NORMAL, Theme.TEXT_MUTED));
        namePanel.add(typeBox);

        JPanel info = new JPanel(new GridLayout(0, 1, 0, 8));
        info.setOpaque(false);
        info.add(namePanel);
        info.add(moodLabel);
        info.add(messageLabel);
        info.add(levelLabel);
        info.add(expBar);
        info.add(Theme.label("Happiness", Theme.FONT_BOLD, Theme.TEXT));
        info.add(happyBar);
        info.add(Theme.label("Know a flashcard: +5 EXP   \u00b7   Right quiz answer: +10 EXP",
                Theme.FONT_SMALL, Theme.TEXT_MUTED));
        info.add(Theme.label("Look up a word: +1 EXP   \u00b7   Each day without studying: -15 happiness",
                Theme.FONT_SMALL, Theme.TEXT_MUTED));

        RoundedPanel card = new RoundedPanel(new BorderLayout(30, 0), 28);
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 36));
        card.add(drawing, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        renameButton.addActionListener(e -> rename());
        typeBox.addActionListener(e -> changeType());
    }

    private void styleBar(JProgressBar bar, java.awt.Color color) {
        bar.setForeground(color);
        bar.setBackground(Theme.BACKGROUND);
        bar.setBorderPainted(false);
        bar.setStringPainted(true);
        bar.setFont(Theme.FONT_SMALL);
        bar.setPreferredSize(new Dimension(0, 18));
    }

    /** Loads the pet from the database each time the page is opened. */
    @Override
    public void refresh() {
        try {
            pet = petDAO.getOrCreate(currentUser.getId());
        } catch (SQLException ex) {
            messageLabel.setText(DBConnection.getFriendlyMessage(ex));
            return;
        }
        LocalDate today = LocalDate.now();
        PetMood mood = pet.getMood(today);
        int happiness = pet.getHappiness(today);

        loading = true;
        typeBox.setSelectedItem(pet.getType());
        loading = false;
        drawing.setType(pet.getType());
        drawing.setMood(mood);
        nameLabel.setText(pet.getName());
        moodLabel.setText("Mood: " + mood.getLabel());
        messageLabel.setText(mood.getMessage());
        levelLabel.setText("Level " + pet.getLevel());
        expBar.setValue(pet.getExpInLevel());
        expBar.setString(pet.getExpInLevel() + " / " + Pet.EXP_PER_LEVEL + " EXP to the next level");
        happyBar.setValue(happiness);
        happyBar.setString(happiness + " / 100");
    }

    /** The user picked another animal in the combo box. */
    private void changeType() {
        if (loading || pet == null) {
            return;
        }
        PetType type = (PetType) typeBox.getSelectedItem();
        try {
            pet.setType(type);
            petDAO.save(pet);
            drawing.setType(type);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rename() {
        if (pet == null) {
            return;
        }
        String name = JOptionPane.showInputDialog(this, "New name for your pet:", pet.getName());
        if (name == null) {
            return; // Cancel
        }
        name = name.trim();
        if (name.isEmpty() || name.length() > Pet.MAX_NAME_LENGTH) {
            JOptionPane.showMessageDialog(this,
                    "The name must be 1 to " + Pet.MAX_NAME_LENGTH + " characters.",
                    "Invalid name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            pet.setName(name);
            petDAO.save(pet);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
