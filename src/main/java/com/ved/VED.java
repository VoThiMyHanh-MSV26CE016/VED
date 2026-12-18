package com.ved;

import com.ved.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class VED {

    public static void main(String[] args) {
        // Use the look of the operating system (Windows style on Windows)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Not important: keep the default Java look
        }

        // Swing windows must be created on the Swing event thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.start();
        });
    }
}