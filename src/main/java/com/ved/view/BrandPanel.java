package com.ved.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Left side of the Login and Register windows: logo, slogan and a simple
 * flat drawing of two books, all painted with Graphics2D (no image files).
 */
public class BrandPanel extends JPanel {

    public BrandPanel() {
        setBackground(Theme.SKY);
        setPreferredSize(new Dimension(400, 0));
    }

    /**
     * Content for the Login and Register windows:
     * this drawing on the left, the given card (the form) on the right.
     */
    public static JPanel wrapWithBrand(JComponent card) {
        JPanel cardArea = new JPanel(new BorderLayout());
        cardArea.setOpaque(false);
        cardArea.setBorder(BorderFactory.createEmptyBorder(24, 8, 24, 28));
        cardArea.add(card, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.SKY);
        content.add(new BrandPanel(), BorderLayout.WEST);
        content.add(cardArea, BorderLayout.CENTER);
        return content;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // fills the background
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;

        // Soft circles in the background
        g2.setColor(new Color(255, 255, 255, 140));
        g2.fillOval(-60, -50, 220, 220);
        g2.fillOval(w - 190, h / 2 - 40, 170, 170);

        // Open book icon above the logo
        int top = h / 7;
        g2.setColor(Theme.NAVY);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx - 44, top, 44, 22, 0, 180);
        g2.drawArc(cx, top, 44, 22, 0, 180);
        g2.drawLine(cx - 44, top + 11, cx - 44, top + 46);
        g2.drawLine(cx + 44, top + 11, cx + 44, top + 46);
        g2.drawLine(cx, top + 11, cx, top + 46);
        g2.drawLine(cx - 44, top + 46, cx + 44, top + 46);
        g2.setColor(Theme.ACCENT);
        g2.fillRect(cx + 22, top + 6, 8, 18); // bookmark

        // Big logo
        g2.setColor(Theme.NAVY);
        g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 72));
        drawCentered(g2, "VED", cx, top + 130);

        // Pill with the full name
        g2.setFont(Theme.FONT_BOLD.deriveFont(15f));
        String name = "English - Vietnamese Dictionary";
        int pillW = g2.getFontMetrics().stringWidth(name) + 36;
        g2.setColor(new Color(0xCFE0FA));
        g2.fillRoundRect(cx - pillW / 2, top + 150, pillW, 34, 34, 34);
        g2.setColor(Theme.NAVY);
        drawCentered(g2, name, cx, top + 172);

        // Slogan
        g2.setFont(new Font(Theme.FONT_NAME, Font.ITALIC, 17));
        g2.setColor(Theme.PRIMARY_DARK);
        drawCentered(g2, "Look up words both ways,", cx, top + 228);
        drawCentered(g2, "fast and easy.", cx, top + 252);
        g2.setColor(Theme.ACCENT);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx - 70, top + 258, 140, 16, 200, 140);

        // Two word "chips", like small flashcards
        drawChip(g2, cx - 150, top + 300, "hello", "xin chào", -4);
        drawChip(g2, cx + 10, top + 340, "book", "quyển sách", 3);

        // Desk + two stacked books
        int desk = h - 48;
        g2.setColor(new Color(0xF2C894));
        g2.fillRoundRect(30, desk, w - 60, 12, 8, 8);
        drawBook(g2, cx - 110, desk - 38, 210, 38, Theme.CORAL, "VI");
        drawBook(g2, cx - 95, desk - 76, 190, 38, Theme.PRIMARY, "EN");

        g2.dispose();
    }

    private void drawBook(Graphics2D g2, int x, int y, int w, int h, Color color, String label) {
        g2.setColor(color);
        g2.fillRoundRect(x, y, w, h, 10, 10);                 // cover
        g2.setColor(new Color(0xFFFDF7));
        g2.fillRect(x + w - 26, y + 5, 22, h - 10);           // pages
        g2.setColor(new Color(0xE3DCCB));
        g2.setStroke(new BasicStroke(1f));
        for (int i = 1; i <= 3; i++) {
            int ly = y + 5 + i * (h - 10) / 4;
            g2.drawLine(x + w - 24, ly, x + w - 6, ly);
        }
        g2.setColor(new Color(255, 255, 255, 90));
        g2.fillRect(x + 12, y + 5, 4, h - 10);                // spine stripe
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.FONT_BOLD.deriveFont(16f));
        g2.drawString(label, x + 28, y + h / 2 + 6);
    }

    /** A small white card with a word and its meaning, slightly rotated. */
    private void drawChip(Graphics2D g2, int x, int y, String word, String meaning, int degrees) {
        Graphics2D c = (Graphics2D) g2.create();
        c.rotate(Math.toRadians(degrees), x + 70, y + 26);
        c.setColor(new Color(0, 0, 0, 18));
        c.fillRoundRect(x + 2, y + 4, 140, 52, 16, 16);       // soft shadow
        c.setColor(Color.WHITE);
        c.fillRoundRect(x, y, 140, 52, 16, 16);
        c.setFont(Theme.FONT_BOLD.deriveFont(15f));
        c.setColor(Theme.NAVY);
        c.drawString(word, x + 14, y + 22);
        c.setFont(Theme.FONT_SMALL.deriveFont(13f));
        c.setColor(Theme.TEXT_MUTED);
        c.drawString(meaning, x + 14, y + 41);
        c.dispose();
    }

    private void drawCentered(Graphics2D g2, String text, int cx, int baseline) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, baseline);
    }
}
