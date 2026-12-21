package com.ved.view;

import com.ved.dao.UserDAO;
import com.ved.exception.UserValidationException;
import com.ved.model.User;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Dialog to create a new (normal) user account.
 * After it closes, getCreatedUsername() returns the new username, or null.
 */
public class RegisterDialog extends JDialog {

    private final UserDAO userDAO = new UserDAO();
    private String createdUsername; // stays null if the user cancels

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final char echoChar = passwordField.getEchoChar();
    private final JButton showButton = Theme.linkButton("Show");
    private final JLabel errorLabel = Theme.label(" ", Theme.FONT_SMALL, Theme.DANGER);
    private final RoundedButton createButton = new RoundedButton("Create Account", RoundedButton.FILLED);
    private final RoundedButton backButton = new RoundedButton("Back to Login", RoundedButton.OUTLINE);

    public RegisterDialog(JFrame owner) {
        super(owner, "VED - Create Account", true); // true = modal
        setContentPane(BrandPanel.wrapWithBrand(buildCard()));

        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> confirmField.requestFocusInWindow());
        confirmField.addActionListener(e -> register());
        createButton.addActionListener(e -> register());
        backButton.addActionListener(e -> dispose());
        showButton.addActionListener(e -> togglePassword());

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(owner);
    }

    public String getCreatedUsername() {
        return createdUsername;
    }

    private JPanel buildCard() {
        JPanel head = new JPanel(new GridLayout(3, 1, 0, 2));
        head.setOpaque(false);
        JLabel title = Theme.label("Create Account", Theme.FONT_TITLE.deriveFont(30f), Theme.NAVY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitle = Theme.label("Join VED and start learning today!",
                Theme.FONT_NORMAL.deriveFont(15f), Theme.TEXT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        head.add(title);
        head.add(subtitle);
        head.add(new JLabel(new LineIcon(LineIcon.BOOK, 26, Theme.PRIMARY)));

        InputField passwordBox = new InputField(passwordField, "Password", LineIcon.LOCK);
        passwordBox.add(showButton, BorderLayout.EAST);

        JLabel askLabel = Theme.label("Already have an account?", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
        askLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setOpaque(false);
        form.add(new InputField(usernameField, "Username (letters, digits, _)", LineIcon.USER));
        form.add(passwordBox);
        form.add(new InputField(confirmField, "Confirm password", LineIcon.LOCK));
        form.add(errorLabel);
        form.add(createButton);
        form.add(askLabel);
        form.add(backButton);

        JLabel footer = Theme.label("Password: at least 6 characters, with a letter and a digit",
                Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 28);
        card.setBorder(BorderFactory.createEmptyBorder(24, 34, 18, 34));
        card.add(head, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void togglePassword() {
        boolean hidden = (passwordField.getEchoChar() != 0);
        char c = hidden ? (char) 0 : echoChar;
        passwordField.setEchoChar(c);
        confirmField.setEchoChar(c);
        showButton.setText(hidden ? "Hide" : "Show");
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        try {
            // 1. Check the input (no database needed)
            User.validateUsername(username);
            User.validateNewPassword(password, confirm);
            // 2. Save the new user
            User user = userDAO.register(username, password);
            createdUsername = user.getUsername();
            JOptionPane.showMessageDialog(this, "Account created. You can log in now.",
                    "Welcome", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (UserValidationException ex) {
            errorLabel.setText(ex.getMessage()); // e.g. "Passwords do not match."
        } catch (SQLException ex) {
            errorLabel.setText(DBConnection.getFriendlyMessage(ex));
        }
    }
}
