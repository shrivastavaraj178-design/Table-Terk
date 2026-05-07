package main;

import ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * MainApp - Entry point of TableTrek
 * Run this class to start the application
 */
public class MainApp {
    public static void main(String[] args) {
        // Use system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // fallback to default
        }

        // Always start Swing on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            System.out.println("Starting TableTrek...");
            new LoginFrame();
        });
    }
}
