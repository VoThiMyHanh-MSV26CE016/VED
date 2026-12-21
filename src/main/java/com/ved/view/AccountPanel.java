package com.ved.view;

import com.ved.dao.UserDAO;
import com.ved.exception.UserValidationException;
import com.ved.model.User;
import com.ved.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Account page: account info and change password.
 * Admins also get a box to reset the password of a user who forgot it.
 */
public class AccountPanel extends JPanel implements Refreshable {

    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();

    private final JLabel memberLabel = Theme.label(" ", Theme.FONT_NORMAL, Theme.TEXT_MUTED);

    private final JPasswordField currentField = new JPasswordField();
    private final JPasswordField newField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JLabel changeMessage = Theme.label(" ", Theme.FONT_SMALL, Theme.DANGER);
    private final RoundedButton changeButton = new RoundedButton("Change password", RoundedButton.FILLED);

    private final JTextField resetUserField = new JTextField();
    private final JPasswordField resetPasswordField = new JPasswordField();
    private final JLabel resetMessage = Theme.label(" ", Theme.FONT_SMALL, Theme.DANGER);
    private final RoundedButton resetButton = new RoundedButton("Reset password", RoundedButton.DANGER);

    public AccountPanel(User currentUser) {
        super(new BorderLayout(14, 14));
        this.currentUser = currentUser;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(Theme.label("Account", Theme.FONT_TITLE, Theme.NAVY));
        header.add(memberLabel);

        // Two cards side by side: change password | admin reset (admins only)
        JPanel cards = new JPanel(new GridLayout(1, 2, 14, 0));
        cards.setOpaque(false);
        cards.add(buildChangeCard());
        if (currentUser.isAdmin()) {
            cards.add(buildResetCard());
        } else {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            cards.add(empty);
        }

        JPanel cardsWrap = new JPanel(new BorderLayout());
        cardsWrap.setOpaque(false);
        cardsWrap.add(cards, BorderLayout.NORTH); // keep the cards at the top, not stretched

        add(header, BorderLayout.NORTH);
        add(cardsWrap, BorderLayout.CENTER);

        changeButton.addActionListener(e -> changePassword());
        confirmField.addActionListener(e -> changePassword());
        resetButton.addActionListener(e -> resetPassword());
    }

    private RoundedPanel buildChangeCard() {
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setOpaque(false);
        form.add(Theme.label("Change password", Theme.FONT_BOLD.deriveFont(17f), Theme.TEXT));
        form.add(new InputField(currentField, "Current password", LineIcon.LOCK));
        form.add(new InputField(newField, "New password", LineIcon.LOCK));
        form.add(new InputField(confirmField, "Confirm new password", LineIcon.LOCK));
        form.add(changeMessage);
        form.add(changeButton);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 22);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel buildResetCard() {
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setOpaque(false);
        form.add(Theme.label("Reset a user's password (admin)", Theme.FONT_BOLD.deriveFont(17f),
                Theme.TEXT));
        form.add(Theme.label("For users who forgot their password.", Theme.FONT_SMALL,
                Theme.TEXT_MUTED));
        form.add(new InputField(resetUserField, "Username", LineIcon.USER));
        form.add(new InputField(resetPasswordField, "New password for this user", LineIcon.LOCK));
        form.add(resetMessage);
        form.add(resetButton);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 22);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        String role = currentUser.isAdmin() ? "Admin" : "User";
        try {
            LocalDate created = userDAO.getCreatedDate(currentUser.getId());
            memberLabel.setText(currentUser.getUsername() + "   \u00b7   " + role
                    + "   \u00b7   Member since " + created);
        } catch (SQLException ex) {
            memberLabel.setText(currentUser.getUsername() + "   \u00b7   " + role);
        }
    }

    private void changePassword() {
        String current = new String(currentField.getPassword());
        String newPassword = new String(newField.getPassword());
        String confirm = new String(confirmField.getPassword());
        try {
            if (current.isEmpty()) {
                throw new UserValidationException("Please enter your current password.");
            }
            User.validateNewPassword(newPassword, confirm); // same rules as Register
            userDAO.changePassword(currentUser.getId(), current, newPassword);
            showMessage(changeMessage, "Password changed.", true);
            currentField.setText("");
            newField.setText("");
            confirmField.setText("");
        } catch (UserValidationException ex) {
            showMessage(changeMessage, ex.getMessage(), false);
        } catch (SQLException ex) {
            showMessage(changeMessage, DBConnection.getFriendlyMessage(ex), false);
        }
    }

    private void resetPassword() {
        if (!currentUser.isAdmin()) {
            return; // second check: only admins
        }
        String username = resetUserField.getText().trim();
        String password = new String(resetPasswordField.getPassword());
        try {
            User.validateUsername(username);
            User.validateNewPassword(password, password);
            if (userDAO.resetPassword(username, password)) {
                showMessage(resetMessage, "New password set for " + username + ".", true);
                resetPasswordField.setText("");
            } else {
                showMessage(resetMessage, "No user called \"" + username + "\".", false);
            }
        } catch (UserValidationException ex) {
            showMessage(resetMessage, ex.getMessage(), false);
        } catch (SQLException ex) {
            showMessage(resetMessage, DBConnection.getFriendlyMessage(ex), false);
        }
    }

    /** Green text for success, red text for errors. */
    private void showMessage(JLabel label, String text, boolean success) {
        label.setForeground(success ? Theme.SUCCESS : Theme.DANGER);
        label.setText(text);
    }
}
