// Name: Fahdil
// Matrix Number: 102733
// Contribution: Created the QuizModule class and implemented quiz evaluation, answer checking, and scoring functionalities.
// Tester : Joeshua

package sdgapp;

import java.util.ArrayList;
import java.util.Collections;

// Interface defining the requirement to verify user answers against correct data
interface Evaluation {
    boolean verifyAnswer(int originalIndex, String selected);
}

// The main class that handles storing quiz content and managing state
public class QuizModule implements Evaluation {
    // Arrays to store quiz data for 20 questions
    protected String[] questions = new String[20]; 
    protected String[] questionTypes = new String[20]; 
    protected String[][] options = new String[20][4];
    protected String[] correctAnswers = new String[20];
    // List used to maintain a randomized sequence of question indices
    protected ArrayList<Integer> indicesOrder = new ArrayList<>();

    // Constructor initializes the pool of data and sets up the initial order
    public QuizModule() {
        initializeUniqueQuizPool();
        resetRandomizedOrder();
    }

    // Populates the arrays with specific SDG 4 related quiz questions and answers
    private void initializeUniqueQuizPool() {

        // Index 0: MCQ regarding SDG 4 target
        questions[0] = "What is the primary target of SDG 4?";
        questionTypes[0] = "MCQ";
        options[0] = new String[]{"Quality Education", "Clean Water", "Zero Hunger", "Life Below Water"};
        correctAnswers[0] = "Quality Education";

        // Index 1: MCQ regarding the deadline year
        questions[1] = "By which year do the United Nations goals aim to achieve SDG targets?";
        questionTypes[1] = "MCQ";
        options[1] = new String[]{"2025", "2030", "2040", "2050"};
        correctAnswers[1] = "2030";

        // Index 2: MCQ regarding region deficits
        questions[2] = "Which region faces the largest primary school enrollment deficit?";
        questionTypes[2] = "MCQ";
        options[2] = new String[]{"Europe", "North America", "Sub-Saharan Africa", "East Asia"};
        correctAnswers[2] = "Sub-Saharan Africa";

        // Index 3: MCQ regarding vocational training access
        questions[3] = "SDG 4 aims to ensure equal access to affordable vocational training for whom?";
        questionTypes[3] = "MCQ";
        options[3] = new String[]{"Only children", "All women and men", "Elite students", "Only professors"};
        correctAnswers[3] = "All women and men";

        // Index 4: MCQ regarding literacy standards
        questions[4] = "What basic literacy tracking standard does SDG 4 prioritize?";
        questionTypes[4] = "MCQ";
        options[4] = new String[]{"Basic Literacy and Numeracy", "Advanced Rocket Science", "Coding Skills only", "Latin Fluency"};
        correctAnswers[4] = "Basic Literacy and Numeracy";

        // Index 5: MCQ regarding scholarship promotion
        questions[5] = "What type of scholarship assistance is explicitly promoted in SDG 4 framework?";
        questionTypes[5] = "MCQ";
        options[5] = new String[]{"International Scholarships", "Sports Scholarships", "Gaming Grants", "None"};
        correctAnswers[5] = "International Scholarships";

        // Index 6: MCQ regarding environmental integration
        questions[6] = "What key environmental topic is integrated directly into the SDG 4 educational goals?";
        questionTypes[6] = "MCQ";
        options[6] = new String[]{"Cryptocurrency mining", "Sustainable Development Lifestyles", "Fashion Design", "Ancient History"};
        correctAnswers[6] = "Sustainable Development Lifestyles";

        // Index 7: True/False question
        questions[7] = "True or False: Quality Education only applies to elementary kids.";
        questionTypes[7] = "TF";
        options[7] = new String[]{"True", "False", "", ""};
        correctAnswers[7] = "False";

        // Index 8: True/False question
        questions[8] = "True or False: Building child-sensitive educational facilities is part of SDG 4.";
        questionTypes[8] = "TF";
        options[8] = new String[]{"True", "False", "", ""};
        correctAnswers[8] = "True";

        // Index 9: True/False question
        questions[9] = "True or False: SDG 4 excludes remote online virtual learning tracks.";
        questionTypes[9] = "TF";
        options[9] = new String[]{"True", "False", "", ""};
        correctAnswers[9] = "False";

        // Index 10: True/False question
        questions[10] = "True or False: Eradicating gender disparities in learning settings is a core objective.";
        questionTypes[10] = "TF";
        options[10] = new String[]{"True", "False", "", ""};
        correctAnswers[10] = "True";

        // Index 11: True/False question
        questions[11] = "True or False: Free primary and secondary schooling should be universally available under SDG 4.";
        questionTypes[11] = "TF";
        options[11] = new String[]{"True", "False", "", ""};
        correctAnswers[11] = "True";

        // Index 12: True/False question
        questions[12] = "True or False: Global adult literacy metrics have already reached 100% perfection.";
        questionTypes[12] = "TF";
        options[12] = new String[]{"True", "False", "", ""};
        correctAnswers[12] = "False";

        // Index 13: True/False question
        questions[13] = "True or False: Teacher training programs in developing nations are actively tracked.";
        questionTypes[13] = "TF";
        options[13] = new String[]{"True", "False", "", ""};
        correctAnswers[13] = "True";

        // Index 14: Fill-in-the-blank question
        questions[14] = "SDG 4 stands for Quality _________ across global communities. (Hint: Starts with E)";
        questionTypes[14] = "BLANK";
        options[14] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[14] = "Education";

        // Index 15: Fill-in-the-blank question
        questions[15] = "The opposite of illiterate is _________. (Hint: Starts with L)";
        questionTypes[15] = "BLANK";
        options[15] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[15] = "Literate";

        // Index 16: Fill-in-the-blank question
        questions[16] = "SDG 4 states that all learning infrastructure environments must be _________ and inclusive.";
        questionTypes[16] = "BLANK";
        options[16] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[16] = "Safe";

        // Index 17: Fill-in-the-blank question
        questions[17] = "To read books smoothly, kids must learn basic skills like literacy and _________.";
        questionTypes[17] = "BLANK";
        options[17] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[17] = "Numeracy";

        // Index 18: Fill-in-the-blank question
        questions[18] = "Higher education institutions include colleges and _________.";
        questionTypes[18] = "BLANK";
        options[18] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[18] = "Universities";

        // Index 19: Fill-in-the-blank question
        questions[19] = "SDG stands for Sustainable _________ Goals.";
        questionTypes[19] = "BLANK";
        options[19] = new String[]{"Type your answer below:", "", "", ""};
        correctAnswers[19] = "Development";
    }

    // Re-initializes and shuffles the list of question indices to randomize quiz order
    public void resetRandomizedOrder() {
        indicesOrder.clear();
        for (int i = 0; i < 20; i++) {
            indicesOrder.add(i);
        }
        Collections.shuffle(indicesOrder); 
    }

    // Maps a current quiz step to the randomized question index
    public int getOriginalQuestionIndex(int sortedStep) {
        return indicesOrder.get(sortedStep);
    }

    // Retrieves the options for a specific question index
    public String[] getQuestionData(int originalIndex) {
        return options[originalIndex];
    }

    // Overloaded method to get question text
    public String getQuestionData(int originalIndex, boolean useRawText) {
        return useRawText ? questions[originalIndex] : questions[originalIndex];
    }

    // Retrieves the type of question (MCQ, TF, or BLANK)
    public String getQuestionType(int originalIndex) {
        return questionTypes[originalIndex];
    }

    // Implementation of interface: compares user input to the stored correct answer, 
    // ignoring case sensitivity and surrounding whitespace
    @Override
    public boolean verifyAnswer(int originalIndex, String selected) {
        return correctAnswers[originalIndex].trim().equalsIgnoreCase(selected.trim());
    }
}