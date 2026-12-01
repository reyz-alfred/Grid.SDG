// Name: Joeshua
// Matrix Number: 102632
// Contribution: Created the RewardSystem interface to define methods for managing rewards, points, and achievement features.
// Tester: Reynoldson

/*
 * This file defines the contract for a reward and gamification system,
 * providing the necessary methods to track user progress and provide feedback.
 */
package sdgapp;

/**
 * RewardSystem Interface - Created by Person 3
 * Defines contract for reward and gamification features
 */
public interface RewardSystem {
    
    /**
     * Awards points to the user based on performance
     * @param pointsToAdd number of points to add
     * @return new total points
     */
    int awardPoints(int pointsToAdd);
    
    /**
     * Calculates and returns appropriate badge based on score
     * @param percentage score percentage (0-100)
     * @return badge name and description
     */
    String calculateBadge(int percentage);
    
    /**
     * Awards stars based on performance (1-5 stars)
     * @param correctAnswers number of correct answers
     * @param totalQuestions total questions attempted
     * @return number of stars earned
     */
    int awardStars(int correctAnswers, int totalQuestions);
    
    /**
     * Checks if user achieved a new high score
     * @param currentScore current session score
     * @return true if this is a new record
     */
    boolean isHighScore(int currentScore);
    
    /**
     * Gets motivational message based on performance
     * @param percentage score percentage
     * @return motivational message string
     */
    String getMotivationalMessage(int percentage);
}