// Name: Joeshua
// Matrix Number: 102632
// Contribution: Created the GamificationSystem class to manage score storage, achievements, and leaderboard features.
//Tester : Reynoldson

package sdgapp;

import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;

/*GamificationSystem handles user scoring, ranking, streak tracking,
  and leaderboard UI generation for the quiz application.
 */
public class GamificationSystem implements RewardSystem {
    // Constants for local storage directory and file paths
    private static final String DATA_DIR = "data";
    private static final String SCORES_FILE = DATA_DIR + File.separator + "scores.txt";
    private static final String HIGH_SCORE_FILE = DATA_DIR + File.separator + "highscore.txt";

    // Variables to track current session progress and overall stats
    private int totalPoints = 0;
    private int currentStars = 0;
    private int highestStreak = 0;
    private int currentStreak = 0;
    private ArrayList<ScoreEntry> leaderboardEntries;

    /*Inner class representing a single record on the leaderboard.
      Implements Comparable to allow sorting by score.
     */
    public static class ScoreEntry implements Comparable<ScoreEntry> {
        private String playerName;
        private int score;
        private int percentage;
        private String badge;
        private int stars;
        private Date date;

        // Constructor to initialize a score entry with current timestamp
        public ScoreEntry(String playerName, int score, int percentage, String badge, int stars) {
            this.playerName = playerName;
            this.score = score;
            this.percentage = percentage;
            this.badge = badge;
            this.stars = stars;
            this.date = new Date();
        }

        // Getter methods for entry data
        public String getPlayerName() { return playerName; }
        public int getScore() { return score; }
        public int getPercentage() { return percentage; }
        public String getBadge() { return badge; }
        public int getStars() { return stars; }
        public Date getDate() { return date; }

        // Comparison logic: sorts entries in descending order of score
        @Override
        public int compareTo(ScoreEntry other) {
            return Integer.compare(other.score, this.score);
        }

        // Serializes entry to a pipe-delimited string format for file storage
        @Override
        public String toString() {
            return String.format("%s|%d|%d|%s|%d|%d", playerName, score, percentage, badge, stars, date.getTime());
        }

        // Factory method to reconstruct a ScoreEntry object from a storage string
        public static ScoreEntry fromString(String line) {
            try {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    ScoreEntry entry = new ScoreEntry(parts[0], Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]), parts[3], Integer.parseInt(parts[4]));
                    entry.date = new Date(Long.parseLong(parts[5]));
                    return entry;
                }
            } catch (Exception e) { }
            return null;
        }
    }

    // Constructor: ensures data folder exists and loads previous game data
    public GamificationSystem() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) dataDir.mkdirs();
        leaderboardEntries = new ArrayList<>();
        loadScoresSilently();
        loadHighStreak();
    }

    // Logic for points awarding; applies a 1.5x multiplier for streaks greater than 2
    @Override
    public int awardPoints(int pointsToAdd) {
        if (pointsToAdd < 0) throw new IllegalArgumentException("Points cannot be negative");
        if (currentStreak > 2) pointsToAdd = (int)(pointsToAdd * 1.5);
        totalPoints += pointsToAdd;
        if (pointsToAdd > 0) {
            currentStreak++;
            if (currentStreak > highestStreak) {
                highestStreak = currentStreak;
                saveHighStreak();
            }
        } else {
            currentStreak = 0;
        }
        return totalPoints;
    }

    // Determines the appropriate badge string based on performance percentage
    @Override
    public String calculateBadge(int percentage) {
        if (percentage >= 90) return "🏆 LEGENDARY MASTER - " + percentage + "% - Outstanding achievement!";
        else if (percentage >= 80) return "⭐ OUTSTANDING! - " + percentage + "% - Planet Saver Badge!";
        else if (percentage >= 60) return "🌟 GOOD! - " + percentage + "% - Eco Warrior Badge!";
        else if (percentage >= 40) return "🌱 GOOD TRY! - " + percentage + "% - Green Citizen Badge!";
        else if (percentage >= 20) return "📚 KEEP GOING! - " + percentage + "% - Apprentice Badge";
        else return "💪 NEVER GIVE UP! - " + percentage + "% - Beginner Badge";
    }

    // Calculates and awards star ratings (0-5) based on correct answer ratio
    @Override
    public int awardStars(int correctAnswers, int totalQuestions) {
        if (totalQuestions <= 0) return 0;
        double percentage = (double) correctAnswers / totalQuestions * 100;
        if (percentage >= 90) currentStars = 5;
        else if (percentage >= 80) currentStars = 4;
        else if (percentage >= 70) currentStars = 3;
        else if (percentage >= 55) currentStars = 2;
        else if (percentage >= 40) currentStars = 1;
        else currentStars = 0;
        return currentStars;
    }

    // Returns true if current score qualifies as a high score against saved entries
    @Override
    public boolean isHighScore(int currentScore) {
        for (ScoreEntry entry : leaderboardEntries) {
            if (entry.getScore() > currentScore) return false;
        }
        return true;
    }

    // Returns encouraging feedback strings based on final performance percentage
    @Override
    public String getMotivationalMessage(int percentage) {
        if (percentage >= 80) return "🌟 AMAZING! You're a true champion of education! 🌟";
        else if (percentage >= 60) return "👍 WELL DONE! Keep pushing for excellence! 👍";
        else if (percentage >= 40) return "📖 GOOD EFFORT! Review and try again for a higher score! 📖";
        else if (percentage >= 20) return "💪 DON'T GIVE UP! Every mistake is a learning opportunity! 💪";
        else return "🌱 KEEP LEARNING! You'll do better next time! 🌱";
    }

    // Persists a new score entry to file, maintaining the top 10 list
    public void saveScore(String playerName, int score, int percentage, String badge, int stars) throws QuizException {
        if (playerName == null || playerName.trim().isEmpty())
            throw new QuizException("Player name cannot be empty");
        if (score < 0) throw new QuizException("Score cannot be negative");

        ScoreEntry newEntry = new ScoreEntry(playerName, score, percentage, badge, stars);
        leaderboardEntries.add(newEntry);
        Collections.sort(leaderboardEntries);
        // Truncate list to top 10
        while (leaderboardEntries.size() > 10) leaderboardEntries.remove(leaderboardEntries.size() - 1);

        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORES_FILE))) {
            for (ScoreEntry entry : leaderboardEntries) writer.println(entry.toString());
        } catch (IOException e) {
            throw new QuizException("Failed to save score: " + e.getMessage(), e);
        }
    }

    // Loads scoreboard data from file and refreshes the internal list
    public void loadScoresFromFile() throws QuizException {
        leaderboardEntries.clear();
        File file = new File(SCORES_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                ScoreEntry entry = ScoreEntry.fromString(line);
                if (entry != null) leaderboardEntries.add(entry);
            }
            Collections.sort(leaderboardEntries);
        } catch (IOException e) {
            throw new QuizException("Failed to load scores: " + e.getMessage(), e);
        }
    }

    // Utility to load scores without throwing exceptions (used during init)
    public void loadScoresSilently() {
        try { loadScoresFromFile(); }
        catch (QuizException e) { leaderboardEntries = new ArrayList<>(); }
    }

    // Saves the highest achieved streak to persistent storage
    private void saveHighStreak() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.println(highestStreak);
            writer.println(new Date().getTime());
        } catch (IOException e) { System.err.println("Could not save high streak: " + e.getMessage()); }
    }

    // Reads the high streak value from persistent storage
    private void loadHighStreak() {
        File file = new File(HIGH_SCORE_FILE);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String streakLine = reader.readLine();
                if (streakLine != null) highestStreak = Integer.parseInt(streakLine.trim());
            } catch (IOException | NumberFormatException e) { highestStreak = 0; }
        }
    }

    // Returns a simple string representation of the leaderboard
    public String getFormattedLeaderboard() {
        if (leaderboardEntries.isEmpty())
            return "🏆 LEADERBOARD 🏆\n\nNo scores yet! Be the first to play!";
        StringBuilder sb = new StringBuilder();
        sb.append("🏆 LEADERBOARD 🏆\n\nRank  Player              Score  Stars  Badge\n");
        sb.append("═══════════════════════════════════════════════════\n");
        int rank = 1;
        for (ScoreEntry entry : leaderboardEntries) {
            String starDisplay = "★".repeat(entry.getStars());
            if (starDisplay.isEmpty()) starDisplay = "-";
            String truncatedName = entry.getPlayerName().length() > 18 ?
                entry.getPlayerName().substring(0,15)+"..." : entry.getPlayerName();
            sb.append(String.format("%-5d %-18s %-6d %-6s %s\n",
                rank, truncatedName, entry.getScore(), starDisplay,
                entry.getBadge().substring(0, Math.min(20, entry.getBadge().length()))));
            rank++;
            if (rank > 10) break;
        }
        sb.append("\n🔥 Your Best Streak: ").append(highestStreak).append(" correct in a row!");
        return sb.toString();
    }

    // Creates and returns a JPanel UI component displaying the leaderboard
    public JPanel getLeaderboardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(45, 12, 84));
        panel.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));

        JLabel title = new JLabel("🏆 TOP SCORES 🏆", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        title.setForeground(new Color(255,215,0));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));

        if (leaderboardEntries.isEmpty()) {
            JLabel emptyMsg = new JLabel("No scores recorded yet. Play a quiz to appear here!");
            emptyMsg.setForeground(Color.LIGHT_GRAY);
            emptyMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(emptyMsg);
        } else {
            JPanel headerPanel = new JPanel(new GridLayout(1,4,10,5));
            headerPanel.setOpaque(false);
            headerPanel.add(createLeaderboardLabel("Rank", Color.CYAN));
            headerPanel.add(createLeaderboardLabel("Player", Color.CYAN));
            headerPanel.add(createLeaderboardLabel("Score", Color.CYAN));
            headerPanel.add(createLeaderboardLabel("Badge", Color.CYAN));
            panel.add(headerPanel);
            panel.add(Box.createVerticalStrut(5));

            int rank = 1;
            for (ScoreEntry entry : leaderboardEntries) {
                JPanel rowPanel = new JPanel(new GridLayout(1,4,10,5));
                rowPanel.setOpaque(false);
                rowPanel.add(createLeaderboardLabel(String.valueOf(rank), Color.WHITE));
                rowPanel.add(createLeaderboardLabel(entry.getPlayerName(), Color.WHITE));
                rowPanel.add(createLeaderboardLabel(String.valueOf(entry.getScore()),
                    entry.getScore()>=300 ? new Color(255,215,0) : Color.WHITE));
                rowPanel.add(createLeaderboardLabel(entry.getBadge().substring(0, Math.min(15, entry.getBadge().length())),
                    new Color(100,255,100)));
                panel.add(rowPanel);
                panel.add(Box.createVerticalStrut(3));
                rank++;
                if (rank > 8) break;
            }
        }

        panel.add(Box.createVerticalStrut(15));

        JLabel streakLabel = new JLabel("🔥 Highest Streak: " + highestStreak + " 🔥", SwingConstants.CENTER);
        streakLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        streakLabel.setForeground(new Color(255,100,100));
        streakLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(streakLabel);

        return panel;
    }

    // Helper method to style leaderboard labels
    private JLabel createLeaderboardLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(color);
        return label;
    }

    // Standard accessors and state resetters
    public int getTotalPoints() { return totalPoints; }
    public int getCurrentStars() { return currentStars; }
    public int getHighestStreak() { return highestStreak; }
    public int getCurrentStreak() { return currentStreak; }
    public ArrayList<ScoreEntry> getLeaderboardEntries() { return new ArrayList<>(leaderboardEntries); }
    public void resetSession() { totalPoints = 0; currentStars = 0; currentStreak = 0; }
    public void updateStreak(int streak) { this.currentStreak = streak; if (streak > highestStreak) { highestStreak = streak; saveHighStreak(); } }
}