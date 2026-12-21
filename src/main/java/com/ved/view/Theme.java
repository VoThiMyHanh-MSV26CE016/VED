package com.ved.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * All colors and fonts of the app in one place.
 * Change a color here and every screen changes.
 */
public final class Theme {

    // ----- Colors -----
    public static final Color PRIMARY = new Color(0x1E88E5);       // main blue: buttons, links
    public static final Color PRIMARY_DARK = new Color(0x1565C0);  // selected text
    public static final Color PRIMARY_LIGHT = new Color(0xE3F2FD); // selected row, active menu item
    public static final Color NAVY = new Color(0x1B3A7A);          // logo and big titles
    public static final Color SKY = new Color(0xE6F0FD);           // login background
    public static final Color ACCENT = new Color(0xFFA000);        // star, streak, pet, ADMIN badge
    public static final Color CORAL = new Color(0xE76F51);         // second book color
    public static final Color SUCCESS = new Color(0x2E7D32);       // correct answer
    public static final Color DANGER = new Color(0xE53935);        // delete, errors
    public static final Color BACKGROUND = new Color(0xF4F6FA);    // window background
    public static final Color CARD = Color.WHITE;                  // cards and panels
    public static final Color TEXT = new Color(0x263238);          // normal text
    public static final Color TEXT_MUTED = new Color(0x78909C);    // hints, small labels
    public static final Color BORDER = new Color(0xDDE3EA);        // thin lines

    // ----- Fonts ("Segoe UI" is on every Windows PC and supports Vietnamese) -----
    public static final String FONT_NAME = "Segoe UI";
    public static final Font FONT_NORMAL = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_TITLE = new Font(FONT_NAME, Font.BOLD, 22);
    public static final Font FONT_WORD = new Font(FONT_NAME, Font.BOLD, 34);

    private Theme() {
        // only constants and static helpers
    }

    /** A label with a given font and color. */
    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** A button that looks like a blue link, e.g. "Forgot password?". */
    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_NORMAL);
        b.setForeground(PRIMARY);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
