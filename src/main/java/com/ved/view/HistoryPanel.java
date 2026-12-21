package com.ved.view;

import com.ved.dao.HistoryDAO;
import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * History page: the last words the user looked up, newest first.
 */
public class HistoryPanel extends WordListPage {

    private final HistoryDAO historyDAO = new HistoryDAO();
    private final RoundedButton clearButton = new RoundedButton("Clear history", RoundedButton.OUTLINE);

    public HistoryPanel(User currentUser) {
        super("History", "No history yet. Words you open in the Dictionary appear here.",
                currentUser);
        topActionPanel.add(clearButton);
        clearButton.addActionListener(e -> clearHistory());
    }

    @Override
    protected List<Word> loadWords() throws SQLException {
        return historyDAO.findRecent(currentUser.getId());
    }

    @Override
    protected void onSelectionChanged() {
        clearButton.setEnabled(!listModel.isEmpty());
    }

    private void clearHistory() {
        int choice = JOptionPane.showConfirmDialog(this, "Delete your whole history?",
                "Clear history", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            historyDAO.clear(currentUser.getId());
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
