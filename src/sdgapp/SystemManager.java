// Name: Reynoldson
// Matrix Number: 102936
// Contribution: Created the SystemManager interface to define system initialization and module coordination methods.
// Tester: Caleb


package sdgapp; // Declares the package where the interface resides

public interface SystemManager {
    // Method to initialize the system
    void launch();
    
    // Method to gracefully shut down the system
    void shutdown();
    
    // Method to save scores, potentially throwing an exception if storage fails
    void saveScoreSafely(String playerName, int score, int percentage, String badge, int stars) throws QuizException;
    
    // Method to retrieve the leaderboard text from the system
    String getLeaderboardText() throws QuizException;
}