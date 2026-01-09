package org.example.app;

import org.example.ui.MainForm;

import javax.swing.*;

public class Program {
    public static void main(String[] args) {
        // Uruchomienie w wątku Swing
        SwingUtilities.invokeLater(() -> {
            new MainForm().setVisible(true);
        });
    }
}