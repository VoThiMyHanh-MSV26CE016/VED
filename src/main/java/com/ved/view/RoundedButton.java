package com.ved.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Flat button with rounded corners.
 * FILLED = blue button (main action), OUTLINE = white button with blue border,
 * DANGER = red, SUCCESS = green (right answer in the Quiz).
 */
public class RoundedButton extends JButton {

    public static final int FILLED = 0;
    public static final int OUTLINE = 1;
    public static final int DANGER = 2;
    public static final int SUCCESS = 3;

    private static final int RADIUS = 14;
    private int style;

    public RoundedButton(String text, int style) {
        super(text);
        setFont(Theme.FONT_BOLD);
        setStyle(style);
        setContentAreaFilled(false); // we paint the background ourselves
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Changes the color style, e.g. to SUCCESS when the answer is right. */
    public void setStyle(int style) {
        this.style = style;
        setForeground(style == OUTLINE ? Theme.PRIMARY : Color.WHITE);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean hover = getModel().isRollover();
        int w = getWidth() - 1;
        int h = getHeight() - 1;

        if (!isEnabled()) {
            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(0, 0, w, h, RADIUS, RADIUS);
        } else if (style == OUTLINE) {
            g2.setColor(hover ? Theme.PRIMARY_LIGHT : Theme.CARD);
            g2.fillRoundRect(0, 0, w, h, RADIUS, RADIUS);
            g2.setColor(Theme.PRIMARY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w, h, RADIUS, RADIUS);
        } else {
            Color base = Theme.PRIMARY;
            if (style == DANGER) {
                base = Theme.DANGER;
            } else if (style == SUCCESS) {
                base = Theme.SUCCESS;
            }
            g2.setColor(hover ? base.darker() : base);
            g2.fillRoundRect(0, 0, w, h, RADIUS, RADIUS);
        }
        g2.dispose();
        super.paintComponent(g); // draws the text on top
    }
}
