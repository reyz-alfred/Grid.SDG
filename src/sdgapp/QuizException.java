// Name: Fahdil
// Matrix Number: 102733
// Contribution: Created the QuizException class to handle quiz-related errors and manage exception handling during quiz execution.
// Tester: Joeshua

package sdgapp;

/*QuizException extends the base Exception class to allow for 
  specialized error handling within the quiz system.
 */
public class QuizException extends Exception {
    
    // Constructor that accepts a custom error message
    public QuizException(String message) {
        super(message);
    }
    
    // Constructor that accepts a custom error message and the underlying cause
    public QuizException(String message, Throwable cause) {
        super(message, cause);
    }
}