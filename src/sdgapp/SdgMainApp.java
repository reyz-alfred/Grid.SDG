// Name: All Members
// Matrix Number: N/A
// Contribution: Developed the SdgMainApp class to manage GUI screens, navigation flow, and user interaction.
// Tester : Reynoldson

package sdgapp; 

import javax.swing.*; // Imports Swing components for GUI creation
import javax.swing.border.LineBorder; // Imports LineBorder for button/component styling
import java.awt.*; // Imports Abstract Window Toolkit for layout and graphics
import java.awt.event.MouseAdapter; // Imports MouseAdapter to handle mouse interaction events
import java.awt.event.MouseEvent; // Imports MouseEvent for button hover logic
import java.io.File; // Imports File class for file system access
import java.io.IOException; // Imports IOException for handling file errors
import java.util.ArrayList; // Imports ArrayList to manage dynamic lists of points
import java.util.Random; // Imports Random to generate random movements for the simulation
import javax.sound.sampled.*; // Imports Sound API for playing audio files

/*Interface to define the contract for switching between different panels*/
interface WindowController {
    void switchPanel(String displayTag);
}

/*Main application class responsible for the UI framework and core game logic flow*/
public class SdgMainApp extends JFrame implements WindowController {
    // CardLayout manager for switching between different application views (Menu, Learn, Quiz, etc.)
    private CardLayout cardLayout = new CardLayout();
    // Container holding all screen panels
    private JPanel containerPanel = new JPanel(cardLayout);
    // Instances of secondary logic components
    private LearningModule learningModule = new LearningModule();
    private GamificationEngine gameEngine = new GamificationEngine();
    private GamificationSystem gamificationSystem;

    // Track state of the current user session
    private int progressIndex = 0;
    // UI components for the Quiz view
    private JLabel quizQuestionLabel, streakLabel, scoreDisplayLabel, timerLabel;
    private JLabel quizProgressLabel;
    private JProgressBar quizProgressBar;
    private JButton[] optionButtons = new JButton[4];
    private JTextField textAnswerField;
    private JPanel inputControlArea;
    private Timer gameCountdownTimer;
    private int remainingSeconds = 15;

    // Setup screen variables for user name entry
    private String preRegisteredPlayerName = "USER";
    private JTextField setupNameInputField;
    private JLabel structuralCountdownLabel;
    private Timer preGameSequenceTimer;
    private int countdownStepValue = 3;

    // Background music clip reference
    private Clip menuBgmClip;

    // TRON Mainframe color palette constants for consistent aesthetic branding
    private final Color TRON_BLACK      = new Color(6, 9, 15);
    private final Color TRON_GRID_BLUE  = new Color(13, 31, 49);
    private final Color TRON_CYAN       = new Color(0, 213, 255);
    private final Color TRON_ORANGE     = new Color(255, 115, 0);
    private final Color TRON_WHITE      = new Color(230, 248, 255);
    private final Color TRON_CORRUPT    = new Color(255, 0, 85);

    /*Initializes the main frame, sets up all panels, and starts background music*/
    public SdgMainApp() {
        setTitle("SDG IV MAINFRAME"); // Set application window title
        setSize(400, 720); // Define window dimensions
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Ensure app closes properly
        setLocationRelativeTo(null); // Center window on screen
        gamificationSystem = new GamificationSystem(); // Initialize backend score storage
        
        // Populate the container with various screens
        containerPanel.add(buildMainMenu(), "MENU");
        containerPanel.add(buildLearningLayout(), "LEARN");
        containerPanel.add(buildQuizLayout(), "QUIZ");
        containerPanel.add(buildNameRegistrationPanel(), "NAME_REGISTRATION");
        containerPanel.add(buildPreGameCountdownPanel(), "COUNTDOWN_SCREEN");
        
        add(containerPanel); // Add container to the frame
        cardLayout.show(containerPanel, "MENU"); // Set default view to Main Menu

        // Initialize and fire up the loopable Main Menu ambient audio track
        startMenuBgmLoop("menu_bgm.wav");
    }

    /*Utility to load custom TTF fonts for the futuristic aesthetic*/
    private Font loadCustomFont(String fontPath, float size) {
        try {
            File fontFile = new File(fontPath); // Locate the font file
            if (fontFile.exists()) {
                // Register and create the font
                Font customFont = Font.createFont(Font.TRUETYPE_FONT, fontFile).deriveFont(Font.BOLD, size);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(customFont);
                return customFont;
            } else {
                System.out.println("Font file not found at " + fontPath + ". Using geometric system fallback.");
            }
        } catch (FontFormatException | IOException e) {
            System.err.println("Error loading custom font: " + e.getMessage());
        }
        // Fallback to standard font if custom loading fails
        return new Font("Century Gothic", Font.BOLD, (int)size);
    }

    /*Starts streaming the background music loop*/
    private void startMenuBgmLoop(String waveFilename) {
        try {
            if (menuBgmClip != null && menuBgmClip.isRunning()) {
                return; // Guard: Audio engine already streaming
            }
            File clipLocation = new File("assets" + File.separator + "audio" + File.separator + waveFilename);
            if (clipLocation.exists()) {
                AudioInputStream stream = AudioSystem.getAudioInputStream(clipLocation);
                menuBgmClip = AudioSystem.getClip();
                menuBgmClip.open(stream); // Prepare audio stream
                menuBgmClip.loop(Clip.LOOP_CONTINUOUSLY); // Enable looping
                menuBgmClip.start(); // Play
            }
        } catch (Exception ex) {
            System.err.println("Menu BGM system link failed: " + ex.getMessage());
        }
    }

    /*Stops the background music track*/
    private void stopMenuBgm() {
        if (menuBgmClip != null && menuBgmClip.isRunning()) {
            menuBgmClip.stop(); // Stop audio playback
            menuBgmClip.close(); // Release system resources
        }
    }

    /*Custom panel component that draws a grid background to match the theme*/
    private class TronGridPanel extends JPanel {

        public TronGridPanel(LayoutManager layout) {
            super(layout);
            setBackground(TRON_BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw grid lines
            g2.setColor(new Color(13, 31, 49, 90));
            for (int i = 0; i < getWidth(); i += 25) {
                g2.drawLine(i, 0, i, getHeight());
            }
            for (int j = 0; j < getHeight(); j += 25) {
                g2.drawLine(0, j, getWidth(), j);
            }
            g2.dispose();
        }
    }

    /*Inner class for the simulated Lightcycle animation on the Main Menu*/
    private class LightcycleBattlePanel extends JPanel {
        private Timer animationTimer; // Timer for animation frames
        private Random rand = new Random(); // RNG for AI movement
        
        private final int SCALE = 6; 
        private int gridWidth, gridHeight;
        private boolean[][] occupiedGrid; // Track where trails are

        // Position/Velocity for Tron and Clu
        private int tronX, tronY, tronDX, tronDY;
        private int cluX, cluY, cluDX, cluDY;
        
        private ArrayList<Point> tronTrail = new ArrayList<>();
        private ArrayList<Point> cluTrail = new ArrayList<>();
        
        private boolean isExploding = false; // Explosion state
        private int explosionX, explosionY, explosionRadius = 0;
        private Color explosionColor = Color.WHITE;

        public LightcycleBattlePanel() {
            setBackground(TRON_BLACK);
            setBorder(BorderFactory.createEmptyBorder(40, 30, 20, 30));
            
            // Simulation loop: updates physics every 25ms
            animationTimer = new Timer(25, e -> {
                if (getWidth() <= 0 || getHeight() <= 0) return;
                
                if (occupiedGrid == null) {
                    resetBattlefield();
                }
                
                if (isExploding) {
                    explosionRadius += 6; // Expand explosion effect
                    if (explosionRadius > 50) {
                        resetBattlefield(); // Restart if explosion finishes
                    }
                } else {
                    updateLightcyclesPhysics(); // Update movement
                }
                repaint();
            });
            animationTimer.start();
        }

        private void resetBattlefield() {
            // Recalculate grid dimensions based on window resize
            gridWidth = getWidth() / SCALE;
            gridHeight = getHeight() / SCALE;
            if (gridWidth <= 0 || gridHeight <= 0) return;
            
            occupiedGrid = new boolean[gridWidth][gridHeight];
            tronTrail.clear();
            cluTrail.clear();
            isExploding = false;
            explosionRadius = 0;

            // Reset start positions
            tronX = gridWidth / 4;
            tronY = gridHeight / 2;
            tronDX = 1; tronDY = 0;

            cluX = (gridWidth * 3) / 4;
            cluY = gridHeight / 2;
            cluDX = -1; cluDY = 0;
        }

        private void updateLightcyclesPhysics() {
            // Logic to randomly change direction or avoid walls
            if (rand.nextInt(12) == 0 || needsEmergencyTurn(tronX, tronY, tronDX, tronDY)) {
                changeDirectionRandomly("TRON");
            }
            if (rand.nextInt(12) == 0 || needsEmergencyTurn(cluX, cluY, cluDX, cluDY)) {
                changeDirectionRandomly("CLU");
            }

            // Move entities
            tronX += tronDX; tronY += tronDY;
            cluX += cluDX; cluY += cluDY;

            // Check collisions with walls or trails
            if (checkCollision(tronX, tronY)) {
                triggerExplosion(tronX, tronY, TRON_CYAN);
                return;
            }
            if (checkCollision(cluX, cluY)) {
                triggerExplosion(cluX, cluY, TRON_ORANGE);
                return;
            }

            // Mark movement in grid
            occupiedGrid[tronX][tronY] = true;
            tronTrail.add(new Point(tronX, tronY));

            occupiedGrid[cluX][cluY] = true;
            cluTrail.add(new Point(cluX, cluY));
        }

        private boolean needsEmergencyTurn(int x, int y, int dx, int dy) {
            int nextX = x + dx;
            int nextY = y + dy;
            return (nextX < 0 || nextX >= gridWidth || nextY < 0 || nextY >= gridHeight || occupiedGrid[nextX][nextY]);
        }

        private void changeDirectionRandomly(String identification) {
            int dx = 0, dy = 0;
            int currentDX = identification.equals("TRON") ? tronDX : cluDX;
            
            if (currentDX != 0) {
                dy = rand.nextBoolean() ? 1 : -1;
            } else {
                dx = rand.nextBoolean() ? 1 : -1;
            }

            if (identification.equals("TRON")) {
                tronDX = dx; tronDY = dy;
            } else {
                cluDX = dx; cluDY = dy;
            }
        }

        private boolean checkCollision(int x, int y) {
            if (x < 0 || x >= gridWidth || y < 0 || y >= gridHeight) return true;
            return occupiedGrid[x][y];
        }

        private void triggerExplosion(int x, int y, Color cycleColor) {
            isExploding = true;
            explosionX = x * SCALE;
            explosionY = y * SCALE;
            explosionRadius = 0;
            explosionColor = cycleColor;
        }

        // Custom render loop for drawing the animation
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw grid background
            g2.setColor(new Color(13, 31, 49, 90));
            for (int i = 0; i < getWidth(); i += 25) {
                g2.drawLine(i, 0, i, getHeight());
            }
            for (int j = 0; j < getHeight(); j += 25) {
                g2.drawLine(0, j, getWidth(), j);
            }

            // Draw Tron light trail
            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(TRON_CYAN);
            for (int i = 1; i < tronTrail.size(); i++) {
                Point p1 = tronTrail.get(i - 1);
                Point p2 = tronTrail.get(i);
                g2.drawLine(p1.x * SCALE, p1.y * SCALE, p2.x * SCALE, p2.y * SCALE);
            }

            // Draw Clu light trail
            g2.setColor(TRON_ORANGE);
            for (int i = 1; i < cluTrail.size(); i++) {
                Point p1 = cluTrail.get(i - 1);
                Point p2 = cluTrail.get(i);
                g2.drawLine(p1.x * SCALE, p1.y * SCALE, p2.x * SCALE, p2.y * SCALE);
            }

            // Draw bikes or explosion
            if (!isExploding) {
                g2.setColor(TRON_WHITE);
                g2.fillRect(tronX * SCALE - 2, tronY * SCALE - 2, 5, 5);
                g2.fillRect(cluX * SCALE - 2, cluY * SCALE - 2, 5, 5);
            } else {
                g2.setColor(explosionColor);
                g2.setStroke(new BasicStroke(3.0f));
                g2.drawOval(explosionX - explosionRadius, explosionY - explosionRadius, explosionRadius * 2, explosionRadius * 2);
                g2.setColor(new Color(255, 255, 255, Math.max(0, 255 - (explosionRadius * 5))));
                g2.fillOval(explosionX - (explosionRadius/2), explosionY - (explosionRadius/2), explosionRadius, explosionRadius);
            }
        }
    }

    /*Construct the Main Menu screen with navigation buttons*/
    private JPanel buildMainMenu() {
        JPanel panel = new LightcycleBattlePanel(); // Uses the custom animation panel as background
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Container for Title and Subtitle
        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(new BoxLayout(titleContainer, BoxLayout.Y_AXIS));
        titleContainer.setOpaque(false);

        JLabel mainTitleLabel = new JLabel("GRID.SDG", SwingConstants.CENTER);
        mainTitleLabel.setFont(loadCustomFont("assets/fonts/TRON.ttf", 32f));
        mainTitleLabel.setForeground(TRON_CYAN);
        mainTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("QUALITY EDUCATION", SwingConstants.CENTER);
        subtitleLabel.setFont(loadCustomFont("assets/fonts/TRON.ttf", 19));
        subtitleLabel.setForeground(TRON_WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel versionLabel = new JLabel("SUSTAINABILITY DEVELOPMENT GOAL 4.0", SwingConstants.CENTER);
        versionLabel.setFont(loadCustomFont("assets/fonts/TRON.ttf", 9));
        versionLabel.setForeground(TRON_ORANGE);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleContainer.add(mainTitleLabel);
        titleContainer.add(Box.createVerticalStrut(5));
        titleContainer.add(subtitleLabel);
        titleContainer.add(Box.createVerticalStrut(5));
        titleContainer.add(versionLabel);

        gbc.gridy = 0;
        gbc.weighty = 0.2;
        panel.add(titleContainer, gbc);

        // Subpanel for menu interaction buttons
        JPanel buttonSubPanel = new JPanel(new GridLayout(3, 1, 0, 15));
        buttonSubPanel.setOpaque(false);

        // Buttons for navigation
        JButton learnBtn = createTransparentTronButton("ARCHIVED MODULE", TRON_CYAN);
        learnBtn.addActionListener(e -> switchPanel("LEARN"));
        buttonSubPanel.add(learnBtn);
        
        JButton quizBtn = createTransparentTronButton("GAMES", TRON_ORANGE);
        quizBtn.addActionListener(e -> {
            setupNameInputField.setText("");
            cardLayout.show(containerPanel, "NAME_REGISTRATION");
        });
        buttonSubPanel.add(quizBtn);
        
        JButton leaderboardBtn = createTransparentTronButton("LEADERBOARD", TRON_CYAN);
        leaderboardBtn.addActionListener(e -> showLeaderboardArcadeOverlay());
        buttonSubPanel.add(leaderboardBtn);

        gbc.gridy = 1;
        gbc.weighty = 0.6;
        panel.add(buttonSubPanel, gbc);

        // Exit button at the bottom
        JButton exitBtn = createTronButton("EXIT MAIN SYSTEM", TRON_CORRUPT);
        exitBtn.setFont(new Font("Impact", Font.PLAIN, 11));
        exitBtn.setPreferredSize(new Dimension(160, 32));
        
        JPanel bottomCenterWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomCenterWrapper.setOpaque(false);
        bottomCenterWrapper.add(exitBtn);

        exitBtn.addActionListener(e -> {
            stopMenuBgm();
            System.exit(0); // Closes application
        });

        gbc.gridy = 2;
        gbc.weighty = 0.2;
        gbc.insets = new Insets(10, 0, 0, 0);
        panel.add(bottomCenterWrapper, gbc);
        
        return panel;
    }

    /*Builds the screen where players enter their names before starting a game*/
    private JPanel buildNameRegistrationPanel() {
        JPanel panel = new TronGridPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel titlePrompt = new JLabel("INPUT USER SIGNATURE", SwingConstants.CENTER);
        titlePrompt.setFont(loadCustomFont("assets/fonts/TRON.ttf", 15));
        titlePrompt.setForeground(TRON_CYAN);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(titlePrompt, gbc);

        setupNameInputField = new JTextField(); // Text entry field
        setupNameInputField.setFont(loadCustomFont("assets/fonts/TRON.ttf", 15));
        setupNameInputField.setHorizontalAlignment(JTextField.CENTER);
        setupNameInputField.setBackground(TRON_GRID_BLUE);
        setupNameInputField.setForeground(TRON_WHITE);
        setupNameInputField.setCaretColor(TRON_CYAN);
        setupNameInputField.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 2));
        setupNameInputField.setPreferredSize(new Dimension(280, 45));
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 40, 0);
        panel.add(setupNameInputField, gbc);

        JButton proceedBtn = createTronButton("CONFIRM ENTRY", TRON_ORANGE);
        proceedBtn.addActionListener(e -> {
            String typedText = setupNameInputField.getText().trim();
            preRegisteredPlayerName = typedText.isEmpty() ? "USER_PROG" : typedText.toUpperCase();
            stopMenuBgm();
            initiateArenaCountdownSequence();
        });
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(proceedBtn, gbc);

        JButton cancelBtn = createTronButton("DEREGISTER CORE", Color.GRAY);
        cancelBtn.addActionListener(e -> switchPanel("MENU"));
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(cancelBtn, gbc);

        return panel;
    }

    /*Simple panel used to display the 3-2-1 countdown timer*/
    private JPanel buildPreGameCountdownPanel() {
        JPanel logicPanel = new JPanel(new BorderLayout());
        logicPanel.setBackground(TRON_BLACK);
        structuralCountdownLabel = new JLabel("3", SwingConstants.CENTER);
        structuralCountdownLabel.setFont(new Font("Impact", Font.PLAIN, 120));
        structuralCountdownLabel.setForeground(TRON_CYAN);
        logicPanel.add(structuralCountdownLabel, BorderLayout.CENTER);
        return logicPanel;
    }

    /*Plays sound effects for the countdown sequence*/
    private void playCountdownSoundAsset(String waveFilename) {
        try {
            File clipLocation = new File("assets" + File.separator + "audio" + File.separator + waveFilename);
            if (clipLocation.exists()) {
                AudioInputStream stream = AudioSystem.getAudioInputStream(clipLocation);
                Clip temporarySoundClip = AudioSystem.getClip();
                temporarySoundClip.open(stream);
                temporarySoundClip.start();
            }
        } catch (Exception ex) {
            System.err.println("Audio transmission exception: " + ex.getMessage());
        }
    }

    /*Manages the timer logic for the 3-2-1 countdown screen*/
    private void initiateArenaCountdownSequence() {
        countdownStepValue = 3;
        structuralCountdownLabel.setText("3");
        structuralCountdownLabel.setFont(new Font("Impact", Font.PLAIN, 120));
        structuralCountdownLabel.setForeground(TRON_CYAN);
        cardLayout.show(containerPanel, "COUNTDOWN_SCREEN");
        
        playCountdownSoundAsset("countdown_tick.wav");

        if (preGameSequenceTimer != null && preGameSequenceTimer.isRunning()) {
            preGameSequenceTimer.stop();
        }

        // Timer to update UI every second
        preGameSequenceTimer = new Timer(1000, event -> {
            countdownStepValue--;
            if (countdownStepValue > 0) {
                structuralCountdownLabel.setText(String.valueOf(countdownStepValue));
                playCountdownSoundAsset("countdown_tick.wav");
            } else if (countdownStepValue == 0) {
                structuralCountdownLabel.setFont(new Font("Impact", Font.PLAIN, 100));
                structuralCountdownLabel.setForeground(TRON_ORANGE);
                structuralCountdownLabel.setText("GO!");
                playCountdownSoundAsset("countdown_start.wav");
            } else {
                preGameSequenceTimer.stop();
                executeArenaMatchStart(); // Start game after countdown ends
            }
        });
        preGameSequenceTimer.start();
    }

    /*Initializes the quiz session*/
    private void executeArenaMatchStart() {
        gameEngine.resetScores();
        gameEngine.startBackgroundMusic();
        progressIndex = 0;
        scoreDisplayLabel.setText("CORE_POINTS: 0000");
        streakLabel.setText("CHAIN: 0");
        cardLayout.show(containerPanel, "QUIZ");
        refreshQuizStep(); // Load first question
        runQuizTimer(); // Start the 15-second per-question timer
    }

    /*UI layout for the learning modules*/
    private JPanel buildLearningLayout() {
        JPanel parentLayout = new JPanel(new BorderLayout());
        parentLayout.setBackground(TRON_BLACK);
        parentLayout.add(learningModule, BorderLayout.CENTER);
        
        // Navigation buttons at the bottom
        JPanel actionTray = new JPanel(new GridLayout(1, 3, 15, 0));
        actionTray.setBackground(TRON_BLACK);
        actionTray.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        
        JButton back = createTronButton("BACK", Color.GRAY);
        back.addActionListener(e -> learningModule.previousContent());
        
        JButton home = createTronButton("MENU", TRON_CORRUPT);
        home.addActionListener(e -> switchPanel("MENU"));
        
        JButton next = createTronButton("FORWARD", TRON_CYAN);
        next.addActionListener(e -> learningModule.nextContent());
        
        actionTray.add(back); actionTray.add(home); actionTray.add(next);
        parentLayout.add(actionTray, BorderLayout.SOUTH);
        return parentLayout;
    }

    /*Builds the main quiz UI screen*/
    private JPanel buildQuizLayout() {
        JPanel quizPanel = new TronGridPanel(new BorderLayout(0, 15));
        quizPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Stats board (score, streak, timer)
        JPanel statsBar = new JPanel(new GridLayout(1, 3, 10, 0));
        statsBar.setOpaque(false);
        
        scoreDisplayLabel = new JLabel("CORE_POINTS: 0000", SwingConstants.LEFT);
        scoreDisplayLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        scoreDisplayLabel.setForeground(TRON_CYAN);
        
        streakLabel = new JLabel("CHAIN: 0", SwingConstants.CENTER);
        streakLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        streakLabel.setForeground(TRON_ORANGE);
        
        timerLabel = new JLabel("CYCLE: 15s", SwingConstants.RIGHT);
        timerLabel.setFont(new Font("Impact", Font.PLAIN, 15));
        timerLabel.setForeground(TRON_WHITE);
        
        statsBar.add(scoreDisplayLabel); statsBar.add(streakLabel); statsBar.add(timerLabel);

        JPanel headerContainer = new JPanel();
        headerContainer.setLayout(new BoxLayout(headerContainer, BoxLayout.Y_AXIS));
        headerContainer.setOpaque(false);
        headerContainer.add(statsBar);
        headerContainer.add(Box.createVerticalStrut(15));

        // Progress bar for the 20-question set
        JPanel progressTrackPanel = new JPanel(new BorderLayout(0, 5));
        progressTrackPanel.setOpaque(false);
        quizProgressLabel = new JLabel("PROGRESS 01 / 20", SwingConstants.LEFT);
        quizProgressLabel.setFont(new Font("Impact", Font.PLAIN, 13));
        quizProgressLabel.setForeground(Color.LIGHT_GRAY);
        
        quizProgressBar = new JProgressBar(0, 20);
        quizProgressBar.setValue(0);
        quizProgressBar.setForeground(TRON_CYAN);
        quizProgressBar.setBackground(TRON_GRID_BLUE);
        quizProgressBar.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 1));
        quizProgressBar.setBorderPainted(true);
        quizProgressBar.setPreferredSize(new Dimension(300, 10));
        
        progressTrackPanel.add(quizProgressLabel, BorderLayout.NORTH);
        progressTrackPanel.add(quizProgressBar, BorderLayout.CENTER);
        headerContainer.add(progressTrackPanel);
        
        quizPanel.add(headerContainer, BorderLayout.NORTH);

        // Question display bubble
        JPanel questionBubble = new JPanel(new BorderLayout());
        questionBubble.setBackground(TRON_GRID_BLUE);
        questionBubble.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 2));
        quizQuestionLabel = new JLabel("", SwingConstants.CENTER);
        quizQuestionLabel.setFont(new Font("Century Gothic", Font.BOLD, 15));
        quizQuestionLabel.setForeground(TRON_WHITE);
        questionBubble.add(quizQuestionLabel, BorderLayout.CENTER);
        quizPanel.add(questionBubble, BorderLayout.CENTER);

        // Card layout container for different answer types (multiple choice vs text)
        inputControlArea = new JPanel(new CardLayout());
        inputControlArea.setOpaque(false);
        inputControlArea.setPreferredSize(new Dimension(300, 240));

        // Grid of multiple choice buttons
        JPanel choiceGrid = new JPanel(new GridLayout(4, 1, 0, 10));
        choiceGrid.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = createTronButton("", TRON_WHITE);
            int selectionIndex = i;
            optionButtons[i].addActionListener(e -> handleAnswerSubmission(optionButtons[selectionIndex].getText(), false));
            choiceGrid.add(optionButtons[i]);
        }
        inputControlArea.add(choiceGrid, "GRID");

        // Text input field setup
        JPanel blankInputGrid = new JPanel(new GridBagLayout());
        blankInputGrid.setOpaque(false);
        GridBagConstraints textGbc = new GridBagConstraints();
        textGbc.fill = GridBagConstraints.HORIZONTAL;
        textGbc.gridx = 0; textGbc.weightx = 1.0;

        textAnswerField = new JTextField();
        textAnswerField.setFont(new Font("Monospaced", Font.BOLD, 16));
        textAnswerField.setHorizontalAlignment(JTextField.CENTER);
        textAnswerField.setBackground(TRON_GRID_BLUE);
        textAnswerField.setForeground(TRON_WHITE);
        textAnswerField.setBorder(BorderFactory.createLineBorder(TRON_ORANGE, 2));
        textAnswerField.setPreferredSize(new Dimension(280, 45));
        
        JButton submitTextBtn = createTronButton("SUBMIT", TRON_CYAN);
        submitTextBtn.addActionListener(e -> handleAnswerSubmission(textAnswerField.getText(), false));
        
        textGbc.gridy = 0; textGbc.insets = new Insets(0, 0, 15, 0);
        blankInputGrid.add(textAnswerField, textGbc);
        textGbc.gridy = 1; textGbc.insets = new Insets(0, 0, 0, 0);
        blankInputGrid.add(submitTextBtn, textGbc);
        
        inputControlArea.add(blankInputGrid, "TEXTFIELD");

        // Footer containing input area and exit button
        JPanel bottomCompositePanel = new JPanel();
        bottomCompositePanel.setLayout(new BoxLayout(bottomCompositePanel, BoxLayout.Y_AXIS));
        bottomCompositePanel.setOpaque(false);
        bottomCompositePanel.add(inputControlArea);
        bottomCompositePanel.add(Box.createVerticalStrut(15));

        JButton exitMidQuizBtn = createTronButton("SHUTDOWN MATCH", TRON_CORRUPT);
        exitMidQuizBtn.setFont(new Font("Century Gothic", Font.BOLD, 11));
        exitMidQuizBtn.setPreferredSize(new Dimension(280, 40));
        exitMidQuizBtn.addActionListener(e -> handleMidQuizExit());

        JPanel exitWrapperPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        exitWrapperPanel.setOpaque(false);
        exitWrapperPanel.add(exitMidQuizBtn);
        
        bottomCompositePanel.add(exitWrapperPanel);
        quizPanel.add(bottomCompositePanel, BorderLayout.SOUTH);

        return quizPanel;
    }

    /*Runs the 15-second timer per question*/
    private void runQuizTimer() {
        if (gameCountdownTimer != null && gameCountdownTimer.isRunning()) gameCountdownTimer.stop();
        gameCountdownTimer = new Timer(1000, e -> {
            remainingSeconds--;
            timerLabel.setText("CYCLE: " + remainingSeconds + "s");
            // Color shift at low time
            if (remainingSeconds <= 5) {
                timerLabel.setForeground(TRON_CORRUPT);
            } else {
                timerLabel.setForeground(TRON_WHITE);
            }
            if (remainingSeconds <= 0) handleAnswerSubmission("", true); // Handle timeout
        });
        gameCountdownTimer.start();
    }

    /*Refreshes the UI to display the next question and resets inputs*/
    private void refreshQuizStep() {
        remainingSeconds = 15;
        timerLabel.setText("CYCLE: 15s");
        timerLabel.setForeground(TRON_WHITE);
        textAnswerField.setText("");
        quizProgressLabel.setText("GRID MATRIX SEGMENT " + String.format("%02d", (progressIndex + 1)) + " / 20");
        quizProgressBar.setValue(progressIndex + 1);
        int targetIndex = gameEngine.getOriginalQuestionIndex(progressIndex);
        quizQuestionLabel.setText("<html><center>" + gameEngine.getQuestionData(targetIndex, false) + "</center></html>");
        String currentType = gameEngine.getQuestionType(targetIndex);
        CardLayout cl = (CardLayout) (inputControlArea.getLayout());
        // Switch between multiple choice and text entry layouts
        if (currentType.equals("BLANK")) {
            cl.show(inputControlArea, "TEXTFIELD");
        } else {
            cl.show(inputControlArea, "GRID");
            String[] details = gameEngine.getQuestionData(targetIndex);
            for (int i = 0; i < 4; i++) {
                if (details[i].isEmpty()) optionButtons[i].setVisible(false);
                else {
                    optionButtons[i].setVisible(true);
                    optionButtons[i].setText(details[i]);
                }
            }
        }
        revalidate();
        repaint();
    }

    /*Processes the player's answer and shows feedback*/
    private void handleAnswerSubmission(String value, boolean isTimeoutEvent) {
        gameCountdownTimer.stop(); // Pause timer
        int targetIndex = gameEngine.getOriginalQuestionIndex(progressIndex);
        String stateTag;
        Color popupBgColor;
        String headerTitle;
        
        // Determine if answer was correct, wrong, or timed out
        if (isTimeoutEvent) {
            gameEngine.processTimeoutLoss();
            stateTag = "TIMEOUT";
            popupBgColor = TRON_ORANGE;
            headerTitle = "⏳ COUNTER DRAINED";
        } else {
            boolean accurate = gameEngine.verifyAnswer(targetIndex, value);
            if (accurate) {
                stateTag = "CORRECT";
                popupBgColor = TRON_GRID_BLUE;
                headerTitle = "⚡ LINK INTEGRITY EXCELLENT";
            } else {
                stateTag = "WRONG";
                popupBgColor = new Color(50, 4, 20);
                headerTitle = "❌ DISK SEGMENT REJECTED";
            }
        }
        
        // Load feedback meme
        String outputMeme = gameEngine.getRandomMemeText(stateTag);
        String imageFilename = gameEngine.getRandomMemeImage(stateTag);
        String imagePath = "assets" + java.io.File.separator + "Pics" + java.io.File.separator + imageFilename;
        
        JPanel feedbackPanel = new JPanel();
        feedbackPanel.setLayout(new BoxLayout(feedbackPanel, BoxLayout.Y_AXIS));
        feedbackPanel.setBackground(popupBgColor);
        feedbackPanel.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 2));
        
        JLabel imageLabel = new JLabel("Meme Picture", SwingConstants.CENTER);
        try {
            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(220, 160, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        } catch (Exception e) {
            imageLabel.setText("[ VECTOR FRAME CORRUPTED ]");
            imageLabel.setForeground(TRON_CORRUPT);
            imageLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        }
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel textLabel = new JLabel("<html><center><font face='Monospaced' size='5' color='#00D5FF'><b>" + outputMeme + "</b></font></center></html>", SwingConstants.CENTER);
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackPanel.add(Box.createVerticalStrut(10));
        feedbackPanel.add(imageLabel);
        feedbackPanel.add(Box.createVerticalStrut(15));
        feedbackPanel.add(textLabel);
        feedbackPanel.add(Box.createVerticalStrut(10));

        // Display feedback dialog
        UIManager.put("OptionPane.background", popupBgColor);
        UIManager.put("Panel.background", popupBgColor);
        JOptionPane.showMessageDialog(this, feedbackPanel, headerTitle, JOptionPane.PLAIN_MESSAGE);
        UIManager.put("OptionPane.background", null);
        UIManager.put("Panel.background", null);
        
        // Update state and proceed
        scoreDisplayLabel.setText("CORE_POINTS: " + String.format("%04d", gameEngine.getScore()));
        streakLabel.setText("CHAIN: " + gameEngine.getStreak());
        progressIndex++;
        if (progressIndex < 20) {
            refreshQuizStep();
            gameCountdownTimer.start();
        } else {
            terminateQuizSession();
        }
    }

    /*Confirm exit during quiz*/
    private void handleMidQuizExit() {
        UIManager.put("OptionPane.background", TRON_BLACK);
        UIManager.put("Panel.background", TRON_BLACK);
        
        int confirm = JOptionPane.showConfirmDialog(this, "<html><font color='#FF0055' face='Monospaced'>Disconnect terminal connection from mainframe grid?</font></html>", "DISCONNECT WARNING", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (gameCountdownTimer != null) gameCountdownTimer.stop();
            gameEngine.stopBackgroundMusic();
            switchPanel("MENU");
        }
    }

    /*Shows high scores/leaderboard*/
    private void showLeaderboardArcadeOverlay() {
        JPanel customLeaderboardPanel = new JPanel(new BorderLayout());
        customLeaderboardPanel.setBackground(TRON_BLACK);
        customLeaderboardPanel.setPreferredSize(new Dimension(340, 450));
        customLeaderboardPanel.setBorder(BorderFactory.createLineBorder(TRON_CYAN, 2));

        JLabel title = new JLabel("[ LEADERBOARD [", SwingConstants.CENTER);
        title.setFont(loadCustomFont("assets/fonts/TRON.ttf", 15f));
        title.setForeground(TRON_CYAN);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        customLeaderboardPanel.add(title, BorderLayout.NORTH);

        JPanel coreDataContainer = gamificationSystem.getLeaderboardPanel();
        coreDataContainer.setBackground(TRON_GRID_BLUE);
        
        // Style children of the loaded leaderboard
        Component[] subElements = coreDataContainer.getComponents();
        for (Component comp : subElements) {
            if (comp instanceof JComponent) {
                ((JComponent) comp).setBackground(TRON_GRID_BLUE);
                comp.setForeground(TRON_WHITE);
                comp.setFont(new Font("Monospaced", Font.PLAIN, 12));
            }
        }
        
        JScrollPane scroller = new JScrollPane(coreDataContainer);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.getViewport().setBackground(TRON_GRID_BLUE);
        customLeaderboardPanel.add(scroller, BorderLayout.CENTER);

        UIManager.put("OptionPane.background", TRON_BLACK);
        UIManager.put("Panel.background", TRON_BLACK);
        JOptionPane.showMessageDialog(this, customLeaderboardPanel, "GRID ARCHIVE", JOptionPane.PLAIN_MESSAGE);
        UIManager.put("OptionPane.background", null);
        UIManager.put("Panel.background", null);
    }

    /*Ends the quiz and saves performance data*/
    private void terminateQuizSession() {
        if (gameCountdownTimer != null) gameCountdownTimer.stop();
        gameEngine.stopBackgroundMusic();
        int maxPossibleScore = 380;  // 2*10 + 18*20
        int finalPercentage = (int) ((gameEngine.getScore() / (double) maxPossibleScore) * 100);
        gameEngine.playEndGameSound(finalPercentage);
        
        String badge = gameEngine.calculateBadge(finalPercentage);
        int starsEarned = gamificationSystem.awardStars(gameEngine.getCorrectCount(), 20);
        try {
            gamificationSystem.saveScore(preRegisteredPlayerName, gameEngine.getScore(), finalPercentage, badge, starsEarned);
        } catch (QuizException e) {
            System.err.println("Database link skipped.");
        }
        // After saving the score, update the persistent highest streak
        int finalStreak = gameEngine.getStreak();     // get the streak from the quiz engine
        gamificationSystem.updateStreak(finalStreak); // this will save to highscore.txt if it's a new record

        String finalOutputMessage = gameEngine.calculateBadge(finalPercentage);
        int correctAnswers = gameEngine.getCorrectCount();
        int wrongAnswers = gameEngine.getWrongCount();
        
        // Show summary panel
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        summaryPanel.setBackground(TRON_BLACK);
        summaryPanel.setBorder(BorderFactory.createLineBorder(TRON_ORANGE, 2));

        JLabel titleLabel = new JLabel("^GAME RESULT^", SwingConstants.CENTER);
        titleLabel.setFont(loadCustomFont("assets/fonts/TRON.ttf", 17f));
        titleLabel.setForeground(TRON_CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(titleLabel);
        summaryPanel.add(Box.createVerticalStrut(20));

        JLabel correctLabel = new JLabel("INTEGRATED RECORDS: " + correctAnswers + " / 20", SwingConstants.CENTER);
        correctLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        correctLabel.setForeground(TRON_WHITE);
        correctLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(correctLabel);
        summaryPanel.add(Box.createVerticalStrut(5));

        JProgressBar correctBar = new JProgressBar(0, 20);
        correctBar.setValue(correctAnswers);
        correctBar.setForeground(TRON_CYAN);
        correctBar.setBackground(TRON_GRID_BLUE);
        correctBar.setStringPainted(true);
        correctBar.setMaximumSize(new Dimension(280, 24));
        correctBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(correctBar);
        summaryPanel.add(Box.createVerticalStrut(15));

        JLabel wrongLabel = new JLabel("SECTOR DROPS: " + wrongAnswers + " / 20", SwingConstants.CENTER);
        wrongLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        wrongLabel.setForeground(TRON_WHITE);
        wrongLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(wrongLabel);
        summaryPanel.add(Box.createVerticalStrut(5));

        JProgressBar wrongBar = new JProgressBar(0, 20);
        wrongBar.setValue(wrongAnswers);
        wrongBar.setForeground(TRON_CORRUPT);
        wrongBar.setBackground(TRON_GRID_BLUE);
        wrongBar.setStringPainted(true);
        wrongBar.setMaximumSize(new Dimension(280, 24));
        wrongBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(wrongBar);
        summaryPanel.add(Box.createVerticalStrut(20));

        JLabel statsLabel = new JLabel("<html><center>"
                + "<font face='Monospaced' color='#CCCCCC'>COMPUTE CLEARANCE:</font> <font face='Impact' color='#FF7300' size='5'><b>" + finalPercentage + "%</b></font><br><br>"
                + "<font face='Monospaced' color='#CCCCCC'>GRID DESIGNATION:</font><br>"
                + "<font face='Century Gothic' color='#00D5FF'><b>" + finalOutputMessage.toUpperCase() + "</b></font>"
                + "</center></html>", SwingConstants.CENTER);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.add(statsLabel);
        summaryPanel.add(Box.createVerticalStrut(15));

        // Assign badge image based on percentage
        String imagePathPrefix = "assets/Pics/";
        String imageFilename = imagePathPrefix + "beginner.png";
        if (finalPercentage >= 80) imageFilename = imagePathPrefix + "planet_saver.png";
        else if (finalPercentage >= 60) imageFilename = imagePathPrefix + "eco_warrior.png";
        else if (finalPercentage >= 40) imageFilename = imagePathPrefix + "green_citizen.png";
        else if (finalPercentage >= 20) imageFilename = imagePathPrefix + "apprentice.png";
        
        JLabel imageDisplayLabel = new JLabel();
        imageDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            ImageIcon baseIcon = new ImageIcon(imageFilename);
            if (baseIcon.getIconWidth() > 0) {
                Image standardImg = baseIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                imageDisplayLabel.setIcon(new ImageIcon(standardImg));
            } else {
                imageDisplayLabel.setText("<html><center><font color='#FFAB40'>[ " + imageFilename + " Asset Missing ]</font></center></html>");
            }
        } catch (Exception ex) {
            imageDisplayLabel.setText("[ ERROR ]");
        }
        summaryPanel.add(imageDisplayLabel);

        UIManager.put("OptionPane.background", TRON_BLACK);
        UIManager.put("Panel.background", TRON_BLACK);
        JOptionPane.showMessageDialog(this, summaryPanel, "GRID OUTPUT DATA", JOptionPane.PLAIN_MESSAGE);
        UIManager.put("OptionPane.background", null);
        UIManager.put("Panel.background", null);
        switchPanel("MENU"); // Go back to main menu
    }

    /*Standard button constructor for UI consistent styling*/
    private JButton createTronButton(String text, Color cyanTrailColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Impact", Font.PLAIN, 15));
        btn.setBackground(TRON_GRID_BLUE);
        btn.setForeground(cyanTrailColor);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(new LineBorder(cyanTrailColor, 2));
        btn.setPreferredSize(new Dimension(280, 50));

        // Hover animation logic
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(cyanTrailColor);
                btn.setForeground(TRON_BLACK);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(TRON_GRID_BLUE);
                btn.setForeground(cyanTrailColor);
            }
        });
        return btn;
    }

    /*Specialized generator for semi-transparent buttons in the menu*/
    private JButton createTransparentTronButton(String text, Color cyanTrailColor) {
        Color transparentBg = new Color(13, 31, 49, 125); 
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Impact", Font.PLAIN, 15));
        btn.setBackground(transparentBg);
        btn.setForeground(cyanTrailColor);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false); 
        btn.setBorder(new LineBorder(cyanTrailColor, 2));
        btn.setPreferredSize(new Dimension(280, 50));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(cyanTrailColor);
                btn.setForeground(TRON_BLACK);
                btn.setOpaque(true);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(transparentBg);
                btn.setForeground(cyanTrailColor);
                btn.setOpaque(false);
            }
        });
        return btn;
    }

    /*Implementation of WindowController to change the active screen*/
    @Override
    public void switchPanel(String displayTag) {
        cardLayout.show(containerPanel, displayTag);
        if (displayTag.equals("MENU")) {
            startMenuBgmLoop("menu_bgm.wav");
        } else {
            stopMenuBgm();
        }
    }

    /*Entry point to launch the application*/
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SdgMainApp().setVisible(true));
    }
}