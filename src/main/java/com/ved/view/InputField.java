package com.ved.view;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Rounded input box: an icon on the left, a text field, and a grey hint
 * ("Username") shown while the field is empty.
 * Works for JTextField and JPasswordField (JPasswordField extends JTextField).
 */
public class InputField extends RoundedPanel {

    private final JTextField field;
    private final String hint;

    public InputField(JTextField field, String hint, int iconType) {
        super(new BorderLayout(10, 0), 14);
        this.field = field;
        this.hint = hint;
        setBorderColor(Theme.BORDER);
        setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

        field.setFont(Theme.FONT_NORMAL.deriveFont(15f));
        field.setForeground(Theme.TEXT);
        field.setBorder(null);
        field.setOpaque(false);

        add(new JLabel(new LineIcon(iconType, 20, Theme.TEXT_MUTED)), BorderLayout.WEST);
        add(field, BorderLayout.CENTER);

        // Blue border while typing in this box
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setBorderColor(Theme.PRIMARY);
            }

            @Override
            public void focusLost(FocusEvent e) {
                setBorderColor(Theme.BORDER);
            }
        });
        // Show or hide the hint when the text changes
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repaint();
            }
        });
    }

    public JTextField getField() {
        return field;
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (field.getDocument().getLength() == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(field.getFont());
            g2.setColor(Theme.TEXT_MUTED);
            int baseline = field.getY() + field.getBaseline(field.getWidth(), field.getHeight());
            g2.drawString(hint, field.getX() + 2, baseline);
            g2.dispose();
        }
    }
}
