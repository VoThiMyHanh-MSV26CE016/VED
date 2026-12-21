package com.ved;

import com.ved.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class VED {

    public static void main(String[] args) {
        // "Metal" look: the same on every computer, and it shows our own colors.
        // (The Windows look ignores the background color of buttons.)
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE); // normal, not bold, text
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Not important: keep the default Java look
        }

        // Swing windows must be created on the Swing event thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
