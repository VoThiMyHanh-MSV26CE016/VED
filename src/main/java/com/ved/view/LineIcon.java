package com.ved.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Small line icons drawn with Graphics2D, so the app needs no image files.
 * It implements the Icon interface, so it works with JLabel and JButton (Ch.8: interface).
 */
public class LineIcon implements Icon {

    public static final int USER = 0;
    public static final int LOCK = 1;
    public static final int BOOK = 2;
    public static final int STAR = 3;
    public static final int CLOCK = 4;
    public static final int CARDS = 5;
    public static final int QUIZ = 6;
    public static final int CHART = 7;
    public static final int PAW = 8;
    public static final int SPEAKER = 9;

    private final int type;
    private final int size;
    private Color color;

    public LineIcon(int type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int s = size;

        switch (type) {
            case USER:
                g2.drawOval(x + s * 3 / 10, y + s / 8, s * 2 / 5, s * 2 / 5);
                g2.drawArc(x + s / 6, y + s * 3 / 5, s * 2 / 3, s * 3 / 5, 0, 180);
                break;
            case LOCK:
                g2.drawRoundRect(x + s / 5, y + s * 9 / 20, s * 3 / 5, s * 9 / 20, 5, 5);
                g2.drawArc(x + s * 3 / 10, y + s / 8, s * 2 / 5, s * 3 / 5, 0, 180);
                break;
            case STAR: {
                int[] xs = new int[10];
                int[] ys = new int[10];
                for (int i = 0; i < 10; i++) {
                    double r = (i % 2 == 0) ? s * 0.45 : s * 0.2; // outer and inner points
                    double angle = Math.toRadians(-90 + i * 36);
                    xs[i] = x + s / 2 + (int) Math.round(r * Math.cos(angle));
                    ys[i] = y + s / 2 + (int) Math.round(r * Math.sin(angle)) + s / 20;
                }
                g2.drawPolygon(xs, ys, 10);
                break;
            }
            case CLOCK:
                g2.drawOval(x + s / 10, y + s / 10, s * 4 / 5, s * 4 / 5);
                g2.drawLine(x + s / 2, y + s / 2, x + s / 2, y + s / 4);
                g2.drawLine(x + s / 2, y + s / 2, x + s * 7 / 10, y + s * 3 / 5);
                break;
            case CARDS:
                g2.drawRoundRect(x + s / 10, y + s / 4, s * 3 / 5, s * 3 / 5, 6, 6);
                g2.drawRoundRect(x + s * 3 / 10, y + s / 10, s * 3 / 5, s * 3 / 5, 6, 6);
                break;
            case QUIZ:
                g2.drawOval(x + s / 10, y + s / 10, s * 4 / 5, s * 4 / 5);
                g2.drawArc(x + s * 7 / 20, y + s / 4, s * 3 / 10, s * 3 / 10, -60, 240);
                g2.drawLine(x + s / 2, y + s * 11 / 20, x + s / 2, y + s * 13 / 20);
                g2.fillOval(x + s / 2 - 2, y + s * 3 / 4 - 2, 4, 4);
                break;
            case CHART:
                g2.drawLine(x + s / 10, y + s * 9 / 10, x + s * 9 / 10, y + s * 9 / 10);
                g2.drawRect(x + s / 5, y + s / 2, s / 6, s * 2 / 5);
                g2.drawRect(x + s * 5 / 12, y + s / 4, s / 6, s * 13 / 20);
                g2.drawRect(x + s * 13 / 20, y + s * 2 / 5, s / 6, s / 2);
                break;
            case PAW:
                g2.fillOval(x + s * 3 / 10, y + s / 2, s * 2 / 5, s * 7 / 20);
                g2.fillOval(x + s / 10, y + s * 7 / 20, s / 6, s / 5);
                g2.fillOval(x + s * 3 / 10, y + s / 6, s / 6, s / 5);
                g2.fillOval(x + s * 8 / 15, y + s / 6, s / 6, s / 5);
                g2.fillOval(x + s * 11 / 15, y + s * 7 / 20, s / 6, s / 5);
                break;
            case SPEAKER: // a loudspeaker with two sound waves
                g2.fillPolygon(new int[]{x + s / 10, x + s * 3 / 10, x + s * 11 / 20, x + s * 11 / 20,
                        x + s * 3 / 10, x + s / 10},
                        new int[]{y + s * 7 / 20, y + s * 7 / 20, y + s / 10, y + s * 9 / 10,
                        y + s * 13 / 20, y + s * 13 / 20}, 6);
                g2.drawArc(x + s * 3 / 10, y + s * 3 / 10, s * 2 / 5, s * 2 / 5, -50, 100);
                g2.drawArc(x + s * 3 / 10, y + s * 3 / 20, s * 7 / 10, s * 7 / 10, -50, 100);
                break;
            default: // BOOK: an open book seen from the front
                int mid = x + s / 2;
                g2.drawLine(mid, y + s / 4, mid, y + s * 4 / 5);
                g2.drawArc(x + s / 10, y + s / 5, s * 2 / 5, s / 5, 0, 180);
                g2.drawArc(mid, y + s / 5, s * 2 / 5, s / 5, 0, 180);
                g2.drawLine(x + s / 10, y + s * 3 / 10, x + s / 10, y + s * 4 / 5);
                g2.drawLine(x + s * 9 / 10, y + s * 3 / 10, x + s * 9 / 10, y + s * 4 / 5);
                g2.drawLine(x + s / 10, y + s * 4 / 5, x + s * 9 / 10, y + s * 4 / 5);
                break;
        }
        g2.dispose();
    }
}
