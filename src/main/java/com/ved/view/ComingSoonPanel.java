package com.ved.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Placeholder for pages that are not built yet (Favorites, Quiz, ...).
 */
public class ComingSoonPanel extends JPanel {

    public ComingSoonPanel(String title, int iconType) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 6));
        text.setOpaque(false);
        text.add(new JLabel(new LineIcon(iconType, 48, Theme.PRIMARY)));
        JLabel titleLabel = Theme.label(title, Theme.FONT_TITLE, Theme.NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel note = Theme.label("This page is coming soon.", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
        note.setHorizontalAlignment(SwingConstants.CENTER);
        text.add(titleLabel);
        text.add(note);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 22);
        card.setBorder(BorderFactory.createEmptyBorder(110, 20, 150, 20));
        card.add(text, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }
}
