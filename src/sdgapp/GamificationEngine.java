// Name: Joeshua
// Matrix Number: 102632
// Contribution: Created the GamificationEngine class to generate points, badges, and reward mechanisms.
// Tester : 

package sdgapp;

import java.io.File;
import javax.sound.sampled.*;

/*Interface defining the contract for reward calculations 
  based on the user's final quiz performance.
 */
interface RewardsSystem {
    String calculateBadge(int finalPercentage);
}

/*GamificationEngine handles the logic for scoring, streaks,
  audio feedback, and visual rewards for the quiz application.
 */
public class GamificationEngine extends QuizModule implements RewardsSystem {
    // Directory path for sound effect files
    private static final String AUDIO_DIR = "assets" + File.separator + "audio";
    
    // Tracking variables for user performance
    private int totalAccumulatedPoints = 0;
    private int winningComboStreak = 0;
    private int correctCount = 0;
    private int wrongCount = 0;
    // Object to manage background music playback
    private Clip backgroundMusicClip;

    // Arrays containing flavor text and filenames for feedback UI
    private final String[] correctMemes = {"BIG BRAIN!", "ON FIRE!", "ACCURATE!", "TO THE MOON!", "CROWN ACQUIRED!"};
    private final String[] incorrectMemes = {"OUCH!", "CALM DOWN!", "ERROR 404!", "STUDY TIME!", "MISSION FAILED!"};
    private final String[] timeoutMemes = {"TOO SLOW!", "ZZZ...", "TIME IS TICKING!", "SPEED RUN CRASHED!", "GHOSTED!"};

    private final String[] correctImages = {"correct(1).png", "correct(2).png", "correct(3).png", "correct(4).png", "correct(5).png"};
    private final String[] incorrectImages = {"wrong(1).png", "wrong(2).png", "wrong(3).png", "wrong(4).png", "wrong(5).png"};
    private final String[] timeoutImages = {"timeout(1).png", "timeout(2).png", "timeout(3).png", "timeout(4).png", "timeout(5).png"};

    // Default constructor
    public GamificationEngine() { super(); }

    /*Overridden method to verify quiz answers and apply gamification logic 
      (streaks, points, and sound cues) based on accuracy.
     */
    @Override
    public boolean verifyAnswer(int originalIndex, String selected) {
        boolean accurate = super.verifyAnswer(originalIndex, selected);
        if (accurate) {
            winningComboStreak++; // Increment streak
            correctCount++;
            // Calculate points: 10 base, doubled if streak > 2
            totalAccumulatedPoints += 10 * (winningComboStreak > 2 ? 2 : 1);
            playSFX("correct.wav");
        } else {
            winningComboStreak = 0; // Reset streak on error
            wrongCount++;
            playSFX("wrong.wav");
        }
        return accurate;
    }

    // Handles logic for when the timer expires, resetting streaks and playing a timeout sound
    public void processTimeoutLoss() {
        winningComboStreak = 0;
        wrongCount++;
        playSFX("timeout.wav");
    }

    // Returns a random meme phrase corresponding to the current game state
    public String getRandomMemeText(String resultState) {
        int index = (int)(Math.random() * 5);
        if (resultState.equals("CORRECT")) return correctMemes[index];
        if (resultState.equals("TIMEOUT")) return timeoutMemes[index];
        return incorrectMemes[index];
    }

    // Returns a random image filename corresponding to the current game state
    public String getRandomMemeImage(String resultState) {
        int index = (int)(Math.random() * 5);
        if (resultState.equals("CORRECT")) return correctImages[index];
        if (resultState.equals("TIMEOUT")) return timeoutImages[index];
        return incorrectImages[index];
    }

    // Determines the final game outcome sound based on the user's final percentage
    public void playEndGameSound(int finalPercentage) {
        playSFX(finalPercentage >= 20 ? "victory.wav" : "try_again.wav");
    }

    /*
     Internal utility method to load and play a sound effect from the assets folder.
     */
    private void playSFX(String filename) {
        try {
            File sfxFile = new File(AUDIO_DIR + File.separator + filename);
            if (sfxFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(sfxFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
            }
        } catch (Exception e) { } // Silent catch for audio errors
    }

    // Starts continuous background music loop
    public void startBackgroundMusic() {
        try {
            File bgmFile = new File(AUDIO_DIR + File.separator + "bgm.wav");
            if (bgmFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bgmFile);
                backgroundMusicClip = AudioSystem.getClip();
                backgroundMusicClip.open(audioStream);
                backgroundMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
                backgroundMusicClip.start();
            }
        } catch (Exception e) { }
    }

    // Stops and cleans up the background music resources
    public void stopBackgroundMusic() {
        if (backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
            backgroundMusicClip.stop();
            backgroundMusicClip.close();
        }
    }

    /*
     Implements reward logic based on percentage thresholds.
     */
    @Override
    public String calculateBadge(int finalPercentage) {
        if (finalPercentage >= 80) return "[Planet Saver Badge]";
        if (finalPercentage >= 60) return "[Eco Warrior Badge]";
        if (finalPercentage >= 40) return "[Green Citizen Badge]";
        if (finalPercentage >= 20) return "[Apprentice Badge]";
        return "[Beginner Badge]";
    }

    // Resets all game progress metrics to prepare for a new session
    public void resetScores() {
        totalAccumulatedPoints = 0;
        winningComboStreak = 0;
        correctCount = 0;
        wrongCount = 0;
        resetRandomizedOrder();
    }

    // Getter methods for external UI or logic access to stats
    public int getCorrectCount() { return correctCount; }
    public int getWrongCount() { return wrongCount; }
    public int getScore() { return totalAccumulatedPoints; }
    public int getStreak() { return winningComboStreak; }
}