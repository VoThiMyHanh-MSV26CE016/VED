package com.ved.view;

import com.ved.dao.UserDAO;
import com.ved.exception.UserValidationException;
import com.ved.model.User;
import com.ved.util.DBConnection;
import com.ved.util.SettingsUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * First window of the app: log in, or open the Register dialog.
 */
public class LoginFrame extends JFrame {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_SECONDS = 30;

    private final UserDAO userDAO = new UserDAO();
    private int failedAttempts = 0;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final char echoChar = passwordField.getEchoChar(); // the dot used to hide the password
    private final JButton showButton = Theme.linkButton("Show");
    private final JCheckBox rememberBox = new JCheckBox("Remember me");
    private final JButton forgotButton = Theme.linkButton("Forgot password?");
    private final JLabel errorLabel = Theme.label(" ", Theme.FONT_SMALL, Theme.DANGER);
    private final RoundedButton loginButton = new RoundedButton("Log In", RoundedButton.FILLED);
    private final RoundedButton registerButton =
            new RoundedButton("Create Account", RoundedButton.OUTLINE);

    public LoginFrame() {
        super("VED - Login");
        setContentPane(BrandPanel.wrapWithBrand(buildCard()));
        addListeners();

        // Fill in the remembered username, if any
        String remembered = SettingsUtil.loadRememberedUsername();
        if (!remembered.isEmpty()) {
            usernameField.setText(remembered);
            rememberBox.setSelected(true);
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
    }

    // ---------- Layout ----------

    private JPanel buildCard() {
        // Title, subtitle and a small book icon
        JPanel head = new JPanel(new GridLayout(3, 1, 0, 2));
        head.setOpaque(false);
        JLabel title = Theme.label("Login", Theme.FONT_TITLE.deriveFont(30f), Theme.NAVY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitle = Theme.label("Welcome back to VED!", Theme.FONT_NORMAL.deriveFont(15f), Theme.TEXT);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel icon = new JLabel(new LineIcon(LineIcon.BOOK, 26, Theme.PRIMARY));
        head.add(title);
        head.add(subtitle);
        head.add(icon);

        // Password box with a "Show" button on the right
        InputField passwordBox = new InputField(passwordField, "Password", LineIcon.LOCK);
        passwordBox.add(showButton, BorderLayout.EAST);

        // "Remember me" on the left, "Forgot password?" on the right
        rememberBox.setOpaque(false);
        rememberBox.setFont(Theme.FONT_NORMAL);
        rememberBox.setForeground(Theme.TEXT);
        JPanel optionRow = new JPanel(new BorderLayout());
        optionRow.setOpaque(false);
        optionRow.add(rememberBox, BorderLayout.WEST);
        optionRow.add(forgotButton, BorderLayout.EAST);

        JLabel askLabel = Theme.label("Don't have an account?", Theme.FONT_NORMAL, Theme.TEXT_MUTED);
        askLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // GridLayout: every row has the same height, so the form lines up neatly
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setOpaque(false);
        form.add(new InputField(usernameField, "Username", LineIcon.USER));
        form.add(passwordBox);
        form.add(optionRow);
        form.add(errorLabel);
        form.add(loginButton);
        form.add(askLabel);
        form.add(registerButton);

        JLabel footer = Theme.label("VED  -  Your smart dictionary", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 28);
        card.setBorder(BorderFactory.createEmptyBorder(24, 34, 18, 34));
        card.add(head, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    // ---------- Events ----------

    private void addListeners() {
        // Enter in either box = click Log In
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> login());
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> openRegister());
        showButton.addActionListener(e -> togglePassword());
        forgotButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Please ask the admin to reset your password.",
                "Forgot password", JOptionPane.INFORMATION_MESSAGE));
    }

    private void togglePassword() {
        boolean hidden = (passwordField.getEchoChar() != 0);
        passwordField.setEchoChar(hidden ? (char) 0 : echoChar); // 0 = show the real text
        showButton.setText(hidden ? "Hide" : "Show");
    }

    // ---------- Actions ----------

    private void login() {
        if (!loginButton.isEnabled()) {
            return; // locked after too many failed attempts
        }
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = userDAO.login(username, password);
            SettingsUtil.saveRememberedUsername(rememberBox.isSelected() ? user.getUsername() : "");
            dispose(); // close the login window
            new MainFrame(user).start();
        } catch (UserValidationException ex) {
            passwordField.setText("");
            if (ex.getMessage().startsWith("Wrong")) {
                failedAttempts++;
            }
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockLogin();
            } else {
                errorLabel.setText(ex.getMessage());
            }
        } catch (SQLException ex) {
            errorLabel.setText(DBConnection.getFriendlyMessage(ex));
        }
    }

    /** Too many wrong passwords: disable Log In for LOCK_SECONDS seconds. */
    private void lockLogin() {
        loginButton.setEnabled(false);
        errorLabel.setText("Too many failed attempts. Please wait " + LOCK_SECONDS + " seconds.");
        Timer unlockTimer = new Timer(LOCK_SECONDS * 1000, e -> {
            failedAttempts = 0;
            loginButton.setEnabled(true);
            errorLabel.setText(" ");
        });
        unlockTimer.setRepeats(false);
        unlockTimer.start();
    }

    private void openRegister() {
        RegisterDialog dialog = new RegisterDialog(this);
        dialog.setVisible(true); // modal: waits here until the dialog closes
        String newUsername = dialog.getCreatedUsername();
        if (newUsername != null) {
            usernameField.setText(newUsername);
            passwordField.setText("");
            errorLabel.setText(" ");
            passwordField.requestFocusInWindow();
        }
    }
}
