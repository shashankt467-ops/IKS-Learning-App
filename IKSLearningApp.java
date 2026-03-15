import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.*;

/**
 * Main application class extending JavaFX Application.
 * Forms the "IKS Learning App" containing a Chatbot, Calculator,
 * Quiz, and Leaderboard.
 */
public class IKSLearningApp extends Application {

    // --- Data Structures for Knowledge and Quiz ---
    // Stores chat responses based on Subject and Keyword
    // Using HashMap<String, Map<String, String>> as required
    private HashMap<String, Map<String, String>> knowledgeBase = new HashMap<>();

    // Stores quiz questions based on Subject
    private Map<String, List<QuizQuestion>> quizData = new HashMap<>();

    // Stores the leaderboard as a List<String> as required
    private List<String> leaderboard = new ArrayList<>();

    // A helper map to track the highest score per user for updating the leaderboard
    private Map<String, Integer> userScores = new HashMap<>();

    // --- Quiz State Variables ---
    private boolean isQuizActive = false;
    private QuizQuestion currentQuestion = null;
    private int sessionScore = 0;
    private Random random = new Random(); // Using Random as required

    // --- UI Components ---
    private TextField nameField;
    private ComboBox<String> modeBox;
    private ComboBox<String> subjectBox;
    private TextField inputField;
    private TextArea outputArea;

    public static void main(String[] args) {
        launch(args); // Entry point for JavaFX
    }

    @Override
    public void start(Stage primaryStage) {
        initData(); // Initialize knowledge base and quiz data

        primaryStage.setTitle("IKS Learning App – Ancient Wisdom × Modern AI");

        // Main layout (VBox organizes elements vertically)
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f4f4f4;");

        // App Title Label
        Label titleLabel = new Label("IKS Learning App – Ancient Wisdom × Modern AI");
        titleLabel.setFont(new Font("Arial", 18));
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        root.getChildren().add(titleLabel);

        // User Name Input
        root.getChildren().add(new Label("User Name:"));
        nameField = new TextField();
        nameField.setPromptText("Enter your name");
        root.getChildren().add(nameField);

        // Mode Selection ComboBox
        root.getChildren().add(new Label("Mode Selection:"));
        modeBox = new ComboBox<>();
        modeBox.getItems().addAll("Chatbot", "Calculator", "Quiz", "Leaderboard");
        modeBox.setValue("Chatbot");
        root.getChildren().add(modeBox);

        // Subject Selection ComboBox
        root.getChildren().add(new Label("Subject Selection:"));
        subjectBox = new ComboBox<>();
        subjectBox.getItems().addAll("Vedas", "Vedic Maths", "Philosophy");
        subjectBox.setValue("Vedas");
        root.getChildren().add(subjectBox);

        // Input Field for Questions/Answers
        root.getChildren().add(new Label("Input / Question / Answer:"));
        inputField = new TextField();
        inputField.setPromptText("Type your question, answer, or two numbers separated by space...");
        inputField.setOnAction(e -> handleRun()); // Listen for 'Enter' key press
        root.getChildren().add(inputField);

        // Run Button
        Button runButton = new Button("Run");
        runButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        runButton.setOnAction(e -> handleRun()); // Event Handling attached to the button
        root.getChildren().add(runButton);

        // Output Area to display responses
        root.getChildren().add(new Label("Output Area:"));
        outputArea = new TextArea();
        outputArea.setEditable(false); // Make it read-only
        outputArea.setWrapText(true);
        outputArea.setPrefHeight(250);
        root.getChildren().add(outputArea);

        // Listeners to reset quiz state if user changes mode or subject mid-quiz
        modeBox.setOnAction(e -> resetQuiz());
        subjectBox.setOnAction(e -> resetQuiz());

        Scene scene = new Scene(root, 500, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Initializes the knowledge base map and quiz data map.
     */
    private void initData() {
        // --- Populate Knowledge Base ---
        Map<String, String> philosophyMap = new HashMap<>();
        philosophyMap.put("karma",
                "Karma refers to the principle of cause and effect, where a person's actions influence their future.");
        philosophyMap.put("dharma",
                "Dharma signifies behaviors that are considered to be in accord with Rta, the order that makes life and universe possible.");
        philosophyMap.put("moksha", "Moksha is the liberation from the cycle of death and rebirth (samsara).");
        philosophyMap.put("atman",
                "Atman is the spiritual life principle of the universe, inherent in the real self of the individual.");
        knowledgeBase.put("Philosophy", philosophyMap);

        Map<String, String> vedasMap = new HashMap<>();
        vedasMap.put("veda",
                "The Vedas are a large body of religious texts originating in ancient India. There are four main Vedas: Rigveda, Yajurveda, Samaveda, and Atharvaveda.");
        knowledgeBase.put("Vedas", vedasMap);

        Map<String, String> mathsMap = new HashMap<>();
        mathsMap.put("sutra",
                "Vedic mathematics consists of 16 sutras (formulas) and 13 sub-sutras used for solving mathematical problems easily.");
        knowledgeBase.put("Vedic Maths", mathsMap);

        // --- Populate Quiz Data ---
        List<QuizQuestion> vedasQuiz = Arrays.asList(
                new QuizQuestion("How many main Vedas are there?", "4"),
                new QuizQuestion("Which is the oldest Veda?", "Rigveda"));
        quizData.put("Vedas", vedasQuiz);

        List<QuizQuestion> mathsQuiz = Arrays.asList(
                new QuizQuestion("What is 12 x 13 using Vedic Maths?", "156"),
                new QuizQuestion("What is 11 x 11?", "121"),
                new QuizQuestion("Is Urdhva Tiryagbhyam a sutra? (yes/no)", "yes"));
        quizData.put("Vedic Maths", mathsQuiz);

        List<QuizQuestion> philosophyQuiz = Arrays.asList(
                new QuizQuestion("What refers to the principle of cause and effect?", "Karma"),
                new QuizQuestion("What is liberation from samsara called?", "Moksha"));
        quizData.put("Philosophy", philosophyQuiz);
    }

    /**
     * Central point for handling user actions based on the selected mode.
     */
    private void handleRun() {
        String mode = modeBox.getValue();
        String subject = subjectBox.getValue();
        String input = inputField.getText().trim();
        String user = nameField.getText().trim();

        if (user.isEmpty()) {
            user = "Guest";
        }

        // Leaderboard mode doesn't need to process the input field text.
        if ("Leaderboard".equals(mode)) {
            showLeaderboard();
            inputField.clear();
            return;
        }

        switch (mode) {
            case "Chatbot":
                if (input.isEmpty()) {
                    outputArea.appendText("Please enter a question for the chatbot.\n\n");
                } else {
                    handleChatbot(subject, input);
                    inputField.clear(); // Clear after processing
                }
                break;
            case "Calculator":
                if (input.isEmpty()) {
                    outputArea.appendText("Please enter two numbers for the calculator.\n\n");
                } else {
                    handleCalculator(input);
                    inputField.clear();
                }
                break;
            case "Quiz":
                // Quiz handles its own flow and shouldn't require initial text to start
                handleQuiz(user, subject, input);
                inputField.clear();
                break;
            default:
                outputArea.appendText("Invalid mode selected.\n\n");
        }
    }

    /**
     * Feature 3A: Chatbot
     * Answers questions based on subject and keywords.
     */
    private void handleChatbot(String subject, String input) {
        outputArea.appendText("You: " + input + "\n");
        String lowerInput = input.toLowerCase();

        // Fetch the hashmap for the specific subject
        Map<String, String> subjectKnowledge = knowledgeBase.getOrDefault(subject, new HashMap<>());

        String response = "Sorry, I don't know this yet.";

        // Loop through the subject knowledge to find keyword matches
        for (Map.Entry<String, String> entry : subjectKnowledge.entrySet()) {
            if (lowerInput.contains(entry.getKey())) {
                response = entry.getValue();
                break; // Stop after first match
            }
        }
        outputArea.appendText("Bot: " + response + "\n\n");
    }

    /**
     * Feature 3B: Vedic Maths Calculator
     * Computes the product of two space-separated numbers.
     */
    private void handleCalculator(String input) {
        outputArea.appendText("Input: " + input + "\n");
        try {
            String[] parts = input.split("\\s+"); // Split input string by spaces
            if (parts.length == 2) {
                long num1 = Long.parseLong(parts[0]);
                long num2 = Long.parseLong(parts[1]);
                long result = num1 * num2;

                outputArea.appendText("Sutra Name: Urdhva Tiryagbhyam\n");
                outputArea.appendText("Result: " + num1 + " x " + num2 + " = " + result + "\n\n");
            } else {
                outputArea.appendText("Error: Please enter exactly two numbers separated by a space.\n\n");
            }
        } catch (NumberFormatException e) {
            outputArea.appendText("Error: Invalid numbers. Please ensure you entered integers.\n\n");
        }
    }

    /**
     * Feature 3C: Quiz System
     * Displays a question first, then checks answer on next input.
     */
    private void handleQuiz(String user, String subject, String input) {
        // Allow the user to quit the quiz
        if (isQuizActive && (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit"))) {
            outputArea.appendText("Quiz stopped. Final Score: " + sessionScore + "\n\n");
            updateLeaderboard(user, sessionScore);
            resetQuiz();
            return;
        }

        // 1. Initial State: Appears first, asks the question
        if (!isQuizActive) {
            isQuizActive = true;
            sessionScore = 0;
            currentQuestion = getRandomQuestion(subject);

            outputArea.appendText("--- Quiz Started for " + user + " (Subject: " + subject + ") ---\n");
            outputArea.appendText("(Type 'quit' or 'exit' anytime to stop the quiz)\n");

            if (currentQuestion != null) {
                outputArea.appendText("Question: " + currentQuestion.question + "\n");
            } else {
                outputArea.appendText("No questions available for this subject.\n\n");
                isQuizActive = false;
            }
            // Return here so the system waits for the user's next input to answer the
            // question
            return;
        }

        // 2. Answering State: Checks user's answer
        if (currentQuestion != null) {
            if (input.isEmpty()) {
                outputArea.appendText("Please enter your answer.\n");
                return;
            }

            outputArea.appendText("Your Answer: " + input + "\n");

            if (input.equalsIgnoreCase(currentQuestion.answer)) {
                sessionScore++;
                outputArea.appendText("Correct! Score updated to: " + sessionScore + "\n");
            } else {
                outputArea.appendText("Wrong! The correct answer is: " + currentQuestion.answer + "\n");
            }

            // Generate the next random question immediately
            currentQuestion = getRandomQuestion(subject);
            if (currentQuestion != null) {
                outputArea.appendText("\nNext Question: " + currentQuestion.question + "\n");
            } else {
                // Failsafe if we run out of questions or lists are empty
                outputArea.appendText("\nNo more questions available.\n");
                updateLeaderboard(user, sessionScore);
                resetQuiz();
            }
        }
    }

    /**
     * Feature 3D: Leaderboard Viewing
     * Displays all stored players and scores to the output.
     */
    private void showLeaderboard() {
        outputArea.appendText("--- Leaderboard ---\n");
        if (leaderboard.isEmpty()) {
            outputArea.appendText("No entries yet. Play a quiz first!\n\n");
        } else {
            for (String entry : leaderboard) {
                outputArea.appendText(entry + "\n");
            }
            outputArea.appendText("\n");
        }
    }

    /**
     * Helper Method: Updates the leaderboard list with the user's best score.
     */
    private void updateLeaderboard(String user, int score) {
        // Keep only the highest score for a user
        int highestScore = userScores.getOrDefault(user, 0);
        if (score > highestScore || (highestScore == 0 && !userScores.containsKey(user))) {
            userScores.put(user, score);
        }

        // Re-generate the List<String> as required by the assignment constraints
        leaderboard.clear();
        for (Map.Entry<String, Integer> entry : userScores.entrySet()) {
            leaderboard.add(entry.getKey() + " - Score: " + entry.getValue());
        }
    }

    /**
     * Helper Method: Grabs a random question for the given subject.
     */
    private QuizQuestion getRandomQuestion(String subject) {
        List<QuizQuestion> questions = quizData.get(subject);
        if (questions == null || questions.isEmpty()) {
            return null;
        }
        int index = random.nextInt(questions.size());
        return questions.get(index);
    }

    /**
     * Helper Method: Resets quiz variables when interrupted by mode or subject
     * changes.
     */
    private void resetQuiz() {
        if (isQuizActive) {
            outputArea.appendText("[Quiz session interrupted. State has been reset.]\n\n");
        }
        isQuizActive = false;
        currentQuestion = null;
        sessionScore = 0;
    }

    /**
     * Simple inner class representing a Quiz Question and its Answer.
     */
    private static class QuizQuestion {
        String question;
        String answer;

        public QuizQuestion(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }
}