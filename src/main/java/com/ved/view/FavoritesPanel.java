package com.ved.view;

import com.ved.dao.FavoriteDAO;
import com.ved.model.User;
import com.ved.model.Word;
import com.ved.util.DBConnection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Favorites page: the words the user saved with the Save button.
 */
public class FavoritesPanel extends WordListPage {

    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final RoundedButton removeButton = new RoundedButton("Remove", RoundedButton.DANGER);

    public FavoritesPanel(User currentUser) {
        super("Favorites", "No favorite words yet. Press Save on a word to add it here.",
                currentUser);
        removeButton.setIcon(new LineIcon(LineIcon.STAR, 16, java.awt.Color.WHITE));
        detailPanel.getActionPanel().add(removeButton);
        removeButton.addActionListener(e -> removeSelected());
    }

    @Override
    protected List<Word> loadWords() throws SQLException {
        return favoriteDAO.findByUser(currentUser.getId());
    }

    @Override
    protected void onSelectionChanged() {
        removeButton.setVisible(getSelectedWord() != null);
    }

    private void removeSelected() {
        Word selected = getSelectedWord();
        if (selected == null) {
            return;
        }
        try {
            favoriteDAO.remove(currentUser.getId(), selected.getId());
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.getFriendlyMessage(ex),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
