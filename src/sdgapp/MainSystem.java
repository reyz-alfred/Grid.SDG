// Name: Reynoldson
// Matrix Number: 102936
// Contribution: Created the MainSystem class to manage system initialization and coordinate interactions between modules.
// Tester: Caleb


package sdgapp; // Declares the package structure for the application

import javax.swing.*; // Imports Swing library for GUI components
import java.awt.*; // Imports AWT for font and graphical settings

// MainSystem serves as the entry point of the application, implementing SystemManager
public class MainSystem implements SystemManager {
    private SdgMainApp app; // Holds a reference to the main application frame

    // Initializes and displays the main application window on the Event Dispatch Thread
    @Override
    public void launch() {
        SwingUtilities.invokeLater(() -> {
            app = new SdgMainApp(); // Creates the instance of the main app
            app.setVisible(true); // Sets the window to visible
        });
    }

    // Handles the clean termination of the application
    @Override
    public void shutdown() {
        if (app != null) app.dispose(); // Releases system resources used by the window
        System.out.println("EcoLearn SDG App closed."); // Log message for debugging
    }

    // Facade method to delegate saving scores to the GamificationSystem
    @Override
    public void saveScoreSafely(String playerName, int score, int percentage, String badge, int stars) throws QuizException {
        GamificationSystem gs = new GamificationSystem(); // Instantiate engine
        gs.saveScore(playerName, score, percentage, badge, stars); // Persist score
    }

    // Facade method to retrieve leaderboard data
    @Override
    public String getLeaderboardText() throws QuizException {
        GamificationSystem gs = new GamificationSystem(); // Instantiate engine
        gs.loadScoresFromFile(); // Refresh data from persistent storage
        return gs.getFormattedLeaderboard(); // Return the printable string
    }

    // Main entry point for the JVM
    public static void main(String[] args) {
        // Global font configuration to ensure cross-platform emoji rendering
        Font emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 14);
        UIManager.put("Label.font", emojiFont);
        UIManager.put("Button.font", emojiFont);
        UIManager.put("Panel.font", emojiFont);
        UIManager.put("OptionPane.font", emojiFont);
        UIManager.put("ProgressBar.font", emojiFont);
        
        try {
            new MainSystem().launch(); // Trigger the launch sequence
        } catch (Exception e) {
            // Display error dialog if the application fails to initialize
            JOptionPane.showMessageDialog(null, "Fatal error: " + e.getMessage(),
                    "Startup Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}