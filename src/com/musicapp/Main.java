package com.musicapp;

import com.musicapp.service.PlaylistManager;
import com.musicapp.ui.MinimalistPlayerFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Minimalist Music Playlist History app.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default look and feel is fine
            }
            PlaylistManager manager = new PlaylistManager();
            MinimalistPlayerFrame frame = new MinimalistPlayerFrame(manager);
            frame.setVisible(true);
        });
    }
}
