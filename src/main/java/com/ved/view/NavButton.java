package com.ved.view;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * One item of the left menu: an icon and a name.
 * The item of the open page is "active" and has a light blue background.
 */
public class NavButton extends JButton {

    private final LineIcon icon;
    private boolean active;

    public NavButton(String text, int iconType) {
        super(text);
        icon = new LineIcon(iconType, 20, Theme.TEXT_MUTED);
        setIcon(icon);
        setIconTextGap(12);
        setHorizontalAlignment(SwingConstants.LEFT);
        setContentAreaFilled(false); // we paint the background ourselves
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 10));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setActive(false);
    }

    public void setActive(boolean active) {
        this.active = active;
        setFont(active ? Theme.FONT_BOLD : Theme.FONT_NORMAL);
        setForeground(active ? Theme.PRIMARY_DARK : Theme.TEXT);
        icon.setColor(active ? Theme.PRIMARY : Theme.TEXT_MUTED);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (active || getModel().isRollover()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? Theme.PRIMARY_LIGHT : Theme.BACKGROUND);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
        super.paintComponent(g); // icon + text
    }
}
