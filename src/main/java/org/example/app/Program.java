package org.example.app;

import org.example.ui.MainForm;

import javax.swing.*;

public class Program {
    static void main() {
        SwingUtilities.invokeLater(() -> new MainForm().setVisible(true));
    }
}