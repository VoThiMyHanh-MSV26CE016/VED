package com.ved.view;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * A simple bar chart drawn with Graphics2D (no chart library needed).
 * The last bar is drawn in orange (today).
 */
public class BarChart extends JComponent {

    private int[] values = new int[0];
    private String[] labels = new String[0];

    public BarChart() {
        setPreferredSize(new Dimension(400, 260));
    }

    /** values and labels must have the same length. */
    public void setData(int[] values, String[] labels) {
        if (values.length != labels.length) {
            throw new IllegalArgumentException("values and labels must have the same length");
        }
        this.values = values;
        this.labels = labels;
        repaint(); // draw again with the new data
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int n = values.length;
        if (n == 0) {
            g2.dispose();
            return;
        }

        int top = 24;                     // room for the numbers above the bars
        int bottom = getHeight() - 28;    // room for the day names under the bars
        int chartHeight = bottom - top;
        int slot = getWidth() / n;        // width for one bar + its gap
        int barWidth = Math.min(48, slot * 3 / 5);

        int max = 1; // at least 1, so we never divide by 0
        for (int v : values) {
            max = Math.max(max, v);
        }

        // Base line
        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(0, bottom, getWidth(), bottom);

        g2.setFont(Theme.FONT_SMALL);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int barHeight = (int) Math.round((double) values[i] / max * chartHeight);
            int x = i * slot + (slot - barWidth) / 2;
            int y = bottom - barHeight;

            g2.setColor(i == n - 1 ? Theme.ACCENT : Theme.PRIMARY);
            if (barHeight > 0) {
                g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10); // round top corners
                int square = Math.min(6, barHeight);
                g2.fillRect(x, bottom - square, barWidth, square);   // square bottom corners
            }

            // Number above the bar, label under it
            g2.setColor(Theme.TEXT);
            String value = String.valueOf(values[i]);
            g2.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, y - 6);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(labels[i], x + (barWidth - fm.stringWidth(labels[i])) / 2, bottom + 20);
        }
        g2.dispose();
    }
}
