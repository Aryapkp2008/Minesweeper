import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.sound.sampled.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MinesweeperGUI extends JFrame {
    private Board board;
    private JPanel boardPanel;
    private JLabel statusLabel;
    private JLabel mineCountLabel;
    private JButton smileyButton;
    private JComboBox<String> difficultyComboBox;
    private javax.swing.Timer timer;
    private JLabel timerLabel;
    private int secondsElapsed;
    private boolean firstClick;
    private final Font boardFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Color bgColor = new Color(192, 192, 192); // Standard Minesweeper gray
    private final Color cellColor = new Color(220, 220, 220); // Light gray for unrevealed cells
    private final Color cellRevealedColor = new Color(200, 200, 200); // Slightly darker gray for revealed cells
    private final Color borderColor = new Color(128, 128, 128); // Darker gray for borders
    private final Color flagColor = new Color(255, 0, 0); // Bright red for flags
    private final Color mineColor = new Color(0, 0, 0); // Black for mines
    private final Color textColor1 = new Color(0, 0, 255);   // Blue
    private final Color textColor2 = new Color(0, 128, 0);  // Green
    private final Color textColor3 = new Color(255, 0, 0);  // Red
    private final Color textColor4 = new Color(0, 0, 128);  // Dark Blue
    private final Color textColor5 = new Color(128, 0, 0);  // Dark Red
    private final Color textColor6 = new Color(0, 128, 128); // Cyan
    private final Color textColor7 = new Color(0, 0, 0);    // Black
    private final Color textColor8 = new Color(128, 128, 128); // Gray
    private final String smileyNormal = "\uD83D\uDE42"; // 🙂
    private final String smileyWin = "\uD83D\uDE0E"; // 😎
    private final String smileyLose = "\uD83D\uDE35"; // 😵
    
    // Theme colors
    private Color currentBgColor;
    private Color currentCellColor;
    private Color currentCellRevealedColor;
    private Color currentBorderColor;
    private String currentTheme = "Classic";
    
    // Dark mode colors
// Removed unused darkModeEnabled field since theme state is tracked by currentTheme
    private final Color darkBgColor = new Color(50, 50, 50);
    private final Color darkCellColor = new Color(80, 80, 80);
    private final Color darkCellRevealedColor = new Color(60, 60, 60);
    private final Color darkBorderColor = new Color(30, 30, 30);
    
    // Ocean theme colors
    private final Color oceanBgColor = new Color(100, 140, 200);
    private final Color oceanCellColor = new Color(150, 200, 255);
    private final Color oceanCellRevealedColor = new Color(120, 170, 220);
    private final Color oceanBorderColor = new Color(70, 100, 150);
    
    // Forest theme colors
    private final Color forestBgColor = new Color(100, 150, 100);
    private final Color forestCellColor = new Color(150, 200, 150);
    private final Color forestCellRevealedColor = new Color(120, 170, 120);
    private final Color forestBorderColor = new Color(70, 100, 70);
    
    // Desert theme colors
    private final Color desertBgColor = new Color(210, 180, 140);
    private final Color desertCellColor = new Color(245, 222, 179);
    private final Color desertCellRevealedColor = new Color(222, 184, 135);
    private final Color desertBorderColor = new Color(160, 120, 90);
    
    // Sound effects
    private boolean soundEnabled = true;
// Removed unused clickSound field since it's not being used anywhere in the code
// Removed unused explosionSound field since it's not being used anywhere in the code
// Removed unused flagSound field since it's not being used anywhere in the code
// Removed unused winSound field since it's not being used anywhere in the code
    
    // High scores and statistics
    private Map<String, Integer> highScores = new HashMap<>();
    private static final String HIGH_SCORES_FILE = "minesweeper_highscores.dat";
    private Map<String, List<GameStatistic>> gameStatistics = new HashMap<>();
    private static final String STATISTICS_FILE = "minesweeper_statistics.dat";
    
    // Game features
    private boolean cheatModeEnabled = false;
    private JCheckBoxMenuItem cheatModeItem;
    private boolean autoFlagEnabled = false;
    private JCheckBoxMenuItem autoFlagItem;
    
    // Custom difficulty
    private int customRows = 12;
    private int customCols = 12;
    private int customMines = 20;
    
    // Save/Load game
    private static final String SAVED_GAME_FILE = "minesweeper_savedgame.dat";
    
    // Game statistics class
    private static class GameStatistic implements Serializable {
        private static final long serialVersionUID = 1L;
        private String difficulty;
        private int time;
        private boolean won;
        private LocalDateTime date;
        
        public GameStatistic(String difficulty, int time, boolean won) {
            this.difficulty = difficulty;
            this.time = time;
            this.won = won;
            this.date = LocalDateTime.now();
        }
        
        @Override
        public String toString() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return date.format(formatter) + " - " + difficulty + ": " + 
                   (won ? "Won" : "Lost") + " in " + time + " seconds";
        }
    }

    private static final int BEGINNER_ROWS = 9;
    private static final int BEGINNER_COLS = 9;
    private static final int BEGINNER_MINES = 10;

    private static final int INTERMEDIATE_ROWS = 16;
    private static final int INTERMEDIATE_COLS = 16;
    private static final int INTERMEDIATE_MINES = 40;

    private static final int EXPERT_ROWS = 16;
    private static final int EXPERT_COLS = 30;
    private static final int EXPERT_MINES = 99;
    
    // Maximum values for custom difficulty
    private static final int MAX_ROWS = 50;
    private static final int MAX_COLS = 50;
    private static final int MAX_MINES = 999;

    public MinesweeperGUI() {
        setTitle("Minesweeper");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        
        // Initialize current colors to default light mode
        currentBgColor = bgColor;
        currentCellColor = cellColor;
        currentCellRevealedColor = cellRevealedColor;
        currentBorderColor = borderColor;
        
        getContentPane().setBackground(currentBgColor);

        // Load high scores and statistics
        loadHighScores();
        loadStatistics();
        
        // Load sound effects
        loadSoundEffects();

        // Create enhanced menu bar
        createMenuBar();

        // Create control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 8));
        controlPanel.setBackground(currentBgColor);

        smileyButton = new JButton(smileyNormal);
        smileyButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32)); // Larger and bolder
        smileyButton.setFocusable(false);
        smileyButton.setBorder(BorderFactory.createRaisedBevelBorder()); // 3D effect
        smileyButton.setBackground(new Color(255, 255, 200)); // Light yellow background
        smileyButton.setToolTipText("New Game");
        smileyButton.setPreferredSize(new Dimension(40, 40)); // Fixed size
        smileyButton.addActionListener(_ -> startNewGame());

        String[] difficulties = {"Beginner", "Intermediate", "Expert", "Custom"};
        difficultyComboBox = new JComboBox<>(difficulties);
        difficultyComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        difficultyComboBox.setFocusable(false);
        difficultyComboBox.addActionListener(_ -> {
            if ("Custom".equals(difficultyComboBox.getSelectedItem())) {
                showCustomDifficultyDialog();
            } else {
                startNewGame();
            }
        });

        mineCountLabel = new JLabel("Mines: 0");
        mineCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        timerLabel = new JLabel("Time: 0");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Add hint button
        JButton hintButton = new JButton("Hint");
        hintButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        hintButton.setFocusable(false);
        hintButton.setToolTipText("Get a hint (reveals a safe cell)");
        hintButton.addActionListener(_ -> provideHint());
        
        // Add auto-solve button
        JButton autoSolveButton = new JButton("Auto-Solve");
        autoSolveButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        autoSolveButton.setFocusable(false);
        autoSolveButton.setToolTipText("Automatically solve the game");
        autoSolveButton.addActionListener(_ -> autoSolve());

        controlPanel.add(smileyButton);
        controlPanel.add(difficultyComboBox);
        controlPanel.add(mineCountLabel);
        controlPanel.add(timerLabel);
        controlPanel.add(hintButton);
        controlPanel.add(autoSolveButton);

        // Create status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());
        statusPanel.setBackground(currentBgColor);
        statusLabel = new JLabel("Welcome to Minesweeper! Left-click to reveal, right-click to flag.");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        statusPanel.add(statusLabel, BorderLayout.CENTER);

        // Create board panel
        boardPanel = new JPanel();
        boardPanel.setBackground(currentBorderColor);
        boardPanel.setBorder(new LineBorder(currentBorderColor, 2)); // Add a border to the board panel

        // Add panels to frame
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(5, 5)); // Add some gaps
        ((JComponent) contentPane).setBorder(new EmptyBorder(5, 5, 5, 5)); // Add padding to the frame
        contentPane.add(controlPanel, BorderLayout.NORTH);
        contentPane.add(boardPanel, BorderLayout.CENTER);
        contentPane.add(statusPanel, BorderLayout.SOUTH);

        // Initialize timer
        timer = new javax.swing.Timer(1000, _ -> {
            secondsElapsed++;
            timerLabel.setText("Time: " + secondsElapsed);
        });

        // Start with beginner difficulty
        startNewGame();
        
        // Add keyboard shortcuts
        addKeyboardShortcuts();
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // Game menu
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        newGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        JMenuItem saveGameItem = new JMenuItem("Save Game");
        saveGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        JMenuItem loadGameItem = new JMenuItem("Load Game");
        loadGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        JMenuItem highScoresItem = new JMenuItem("High Scores");
        JMenuItem statisticsItem = new JMenuItem("Game Statistics");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newGameItem.addActionListener(_ -> startNewGame());
        saveGameItem.addActionListener(_ -> saveGame());
        loadGameItem.addActionListener(_ -> loadGame());
        highScoresItem.addActionListener(_ -> showHighScores());
        statisticsItem.addActionListener(_ -> showStatistics());
        exitItem.addActionListener(_ -> System.exit(0));
        
        gameMenu.add(newGameItem);
        gameMenu.add(saveGameItem);
        gameMenu.add(loadGameItem);
        gameMenu.addSeparator();
        gameMenu.add(highScoresItem);
        gameMenu.add(statisticsItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        
        // Options menu
        JMenu optionsMenu = new JMenu("Options");
        
        // Theme submenu
        JMenu themeMenu = new JMenu("Theme");
        ButtonGroup themeGroup = new ButtonGroup();
        
        JRadioButtonMenuItem classicThemeItem = new JRadioButtonMenuItem("Classic", true);
        JRadioButtonMenuItem darkThemeItem = new JRadioButtonMenuItem("Dark");
        JRadioButtonMenuItem oceanThemeItem = new JRadioButtonMenuItem("Ocean");
        JRadioButtonMenuItem forestThemeItem = new JRadioButtonMenuItem("Forest");
        JRadioButtonMenuItem desertThemeItem = new JRadioButtonMenuItem("Desert");
        
        classicThemeItem.addActionListener(_ -> setTheme("Classic"));
        darkThemeItem.addActionListener(_ -> setTheme("Dark"));
        oceanThemeItem.addActionListener(_ -> setTheme("Ocean"));
        forestThemeItem.addActionListener(_ -> setTheme("Forest"));
        desertThemeItem.addActionListener(_ -> setTheme("Desert"));
        
        themeGroup.add(classicThemeItem);
        themeGroup.add(darkThemeItem);
        themeGroup.add(oceanThemeItem);
        themeGroup.add(forestThemeItem);
        themeGroup.add(desertThemeItem);
        
        themeMenu.add(classicThemeItem);
        themeMenu.add(darkThemeItem);
        themeMenu.add(oceanThemeItem);
        themeMenu.add(forestThemeItem);
        themeMenu.add(desertThemeItem);
        
        JCheckBoxMenuItem soundItem = new JCheckBoxMenuItem("Sound Effects", true);
        soundItem.addActionListener(_ -> soundEnabled = soundItem.isSelected());
        
        cheatModeItem = new JCheckBoxMenuItem("Cheat Mode");
        cheatModeItem.addActionListener(_ -> {
            cheatModeEnabled = cheatModeItem.isSelected();
            updateBoardGUI(); // Refresh the board to show/hide mines
        });
        
        autoFlagItem = new JCheckBoxMenuItem("Auto-Flag Safe Cells");
        autoFlagItem.addActionListener(_ -> {
            autoFlagEnabled = autoFlagItem.isSelected();
            if (autoFlagEnabled && !firstClick) {
                autoFlagSafeCells();
            }
        });
        
        optionsMenu.add(themeMenu);
        optionsMenu.addSeparator();
        optionsMenu.add(soundItem);
        optionsMenu.add(cheatModeItem);
        optionsMenu.add(autoFlagItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem instructionsItem = new JMenuItem("How to Play");
        JMenuItem tipsItem = new JMenuItem("Tips & Strategies");
        JMenuItem aboutItem = new JMenuItem("About");
        
        instructionsItem.addActionListener(_ -> showInstructions());
        tipsItem.addActionListener(_ -> showTips());
        aboutItem.addActionListener(_ -> showAbout());
        
        helpMenu.add(instructionsItem);
        helpMenu.add(tipsItem);
        helpMenu.add(aboutItem);
        
        menuBar.add(gameMenu);
        menuBar.add(optionsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void addKeyboardShortcuts() {
        // Add keyboard shortcuts for common actions
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                if (e.getKeyCode() == KeyEvent.VK_F2) {
                    startNewGame();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_F1) {
                    showInstructions();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_H && e.isControlDown()) {
                    provideHint();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_A && e.isControlDown()) {
                    autoSolve();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_S && e.isControlDown()) {
                    saveGame();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_L && e.isControlDown()) {
                    loadGame();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_F && e.isControlDown()) {
                    autoFlagSafeCells();
                    return true;
                }
            }
            return false;
        });
    }
    
    private void loadSoundEffects() {
        try {
            // In a real implementation, you would load actual sound files
            // This is a placeholder for demonstration purposes
            // clickSound = AudioSystem.getClip();
            // clickSound.open(AudioSystem.getAudioInputStream(new File("sounds/click.wav")));
            // Similar for other sounds
        } catch (Exception e) {
            System.err.println("Error loading sound effects: " + e.getMessage());
            soundEnabled = false;
        }
    }
    
    @SuppressWarnings("unused")
    private void playSound(Clip sound) {
        if (soundEnabled && sound != null) {
            sound.setFramePosition(0);
            sound.start();
        }
    }
    
    private void setTheme(String theme) {
        currentTheme = theme;
        
        switch (theme) {
            case "Dark":
                currentBgColor = darkBgColor;
                currentCellColor = darkCellColor;
                currentCellRevealedColor = darkCellRevealedColor;
                currentBorderColor = darkBorderColor;
                statusLabel.setForeground(Color.WHITE);
                mineCountLabel.setForeground(Color.WHITE);
                timerLabel.setForeground(Color.WHITE);
                break;
            case "Ocean":
                currentBgColor = oceanBgColor;
                currentCellColor = oceanCellColor;
                currentCellRevealedColor = oceanCellRevealedColor;
                currentBorderColor = oceanBorderColor;
                statusLabel.setForeground(Color.WHITE);
                mineCountLabel.setForeground(Color.WHITE);
                timerLabel.setForeground(Color.WHITE);
                break;
            case "Forest":
                currentBgColor = forestBgColor;
                currentCellColor = forestCellColor;
                currentCellRevealedColor = forestCellRevealedColor;
                currentBorderColor = forestBorderColor;
                statusLabel.setForeground(Color.WHITE);
                mineCountLabel.setForeground(Color.WHITE);
                timerLabel.setForeground(Color.WHITE);
                break;
            case "Desert":
                currentBgColor = desertBgColor;
                currentCellColor = desertCellColor;
                currentCellRevealedColor = desertCellRevealedColor;
                currentBorderColor = desertBorderColor;
                statusLabel.setForeground(Color.BLACK);
                mineCountLabel.setForeground(Color.BLACK);
                timerLabel.setForeground(Color.BLACK);
                break;
            default: // Classic
                currentBgColor = bgColor;
                currentCellColor = cellColor;
                currentCellRevealedColor = cellRevealedColor;
                currentBorderColor = borderColor;
                statusLabel.setForeground(Color.BLACK);
                mineCountLabel.setForeground(Color.BLACK);
                timerLabel.setForeground(Color.BLACK);
                break;
        }
        
        // Update UI components
        getContentPane().setBackground(currentBgColor);
        boardPanel.setBackground(currentBorderColor);
        boardPanel.setBorder(new LineBorder(currentBorderColor, 2));
        
        for (Component comp : getContentPane().getComponents()) {
            if (comp instanceof JPanel) {
                comp.setBackground(currentBgColor);
            }
        }
        
        // Update board cells
        updateBoardGUI();
    }
    
    @SuppressWarnings("unused")
    private void toggleDarkMode() {
        if ("Dark".equals(currentTheme)) {
            setTheme("Classic");
        } else {
            setTheme("Dark");
        }
    }
    
    private void provideHint() {
        if (board.isGameOver() || firstClick) {
            return; // No hints before first click or after game over
        }
        
        // Find a safe cell to reveal
        Cell[][] cells = board.getCells();
        ArrayList<Cell> safeCells = new ArrayList<>();
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                Cell cell = cells[i][j];
                if (!cell.isRevealed() && !cell.isFlagged() && !cell.isMine()) {
                    safeCells.add(cell);
                }
            }
        }
        
        if (!safeCells.isEmpty()) {
            // Pick a random safe cell
            Cell hintCell = safeCells.get(new Random().nextInt(safeCells.size()));
            
            // Highlight the cell temporarily
            hintCell.setBackground(Color.YELLOW);
            javax.swing.Timer hintTimer = new javax.swing.Timer(1500, _ -> {
                hintCell.setBackground(currentCellColor);
                handleLeftClick(hintCell.getRow(), hintCell.getCol());
            });
            hintTimer.setRepeats(false);
            hintTimer.start();
            
            statusLabel.setText("Hint: A safe cell has been highlighted!");
        } else {
            statusLabel.setText("No safe cells available for a hint!");
        }
    }
    
    private void loadHighScores() {
        File highScoreFile = new File(HIGH_SCORES_FILE);
        if (!highScoreFile.exists()) {
            highScores = new HashMap<>();
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(HIGH_SCORES_FILE))) {
            @SuppressWarnings("unchecked")
            Map<String, Integer> loadedScores = (Map<String, Integer>) ois.readObject();
            highScores = loadedScores;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading high scores: " + e.getMessage());
            highScores = new HashMap<>();
            // Show error only in debug mode or log to file
            // statusLabel.setText("Could not load high scores");
        }
    }
    
    private void saveHighScores() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HIGH_SCORES_FILE))) {
            oos.writeObject(highScores);
        } catch (IOException e) {
            System.err.println("Error saving high scores: " + e.getMessage());
            // Show user-friendly error message
            statusLabel.setText("Could not save high scores");
        }
    }
    
    private void loadStatistics() {
        File statisticsFile = new File(STATISTICS_FILE);
        if (!statisticsFile.exists()) {
            gameStatistics = new HashMap<>();
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STATISTICS_FILE))) {
            @SuppressWarnings("unchecked")
            Map<String, List<GameStatistic>> loadedStats = (Map<String, List<GameStatistic>>) ois.readObject();
            gameStatistics = loadedStats;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading statistics: " + e.getMessage());
            gameStatistics = new HashMap<>();
            // Show error only in debug mode or log to file
            // statusLabel.setText("Could not load game statistics");
        }
    }
    
    private void saveStatistics() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STATISTICS_FILE))) {
            oos.writeObject(gameStatistics);
        } catch (IOException e) {
            System.err.println("Error saving statistics: " + e.getMessage());
            // Show user-friendly error message
            statusLabel.setText("Could not save game statistics");
        }
    }
    
    private void addStatistic(String difficulty, int time, boolean won) {
        if (!gameStatistics.containsKey(difficulty)) {
            gameStatistics.put(difficulty, new ArrayList<>());
        }
        gameStatistics.get(difficulty).add(new GameStatistic(difficulty, time, won));
        saveStatistics();
    }
    
    private void showHighScores() {
        StringBuilder highScoreText = new StringBuilder("High Scores:\n");
        if (highScores.isEmpty()) {
            highScoreText.append("No high scores yet!");
        } else {
            for (Map.Entry<String, Integer> entry : highScores.entrySet()) {
                highScoreText.append(entry.getKey()).append(": ").append(entry.getValue()).append(" seconds\n");
            }
        }
        JOptionPane.showMessageDialog(this, highScoreText.toString(), "High Scores", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showStatistics() {
        if (gameStatistics.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No game statistics available yet!", 
                                         "Game Statistics", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create a tabbed pane for different difficulty levels
        JTabbedPane tabbedPane = new JTabbedPane();
        
        for (Map.Entry<String, List<GameStatistic>> entry : gameStatistics.entrySet()) {
            String difficulty = entry.getKey();
            List<GameStatistic> stats = entry.getValue();
            
            // Calculate summary statistics
            int gamesPlayed = stats.size();
            int gamesWon = (int) stats.stream().filter(s -> s.won).count();
            double winRate = gamesPlayed > 0 ? (double) gamesWon / gamesPlayed * 100 : 0;
            double avgTime = stats.stream().mapToInt(s -> s.time).average().orElse(0);
            
            // Create summary panel
            JPanel summaryPanel = new JPanel(new GridLayout(4, 2, 5, 5));
            summaryPanel.add(new JLabel("Games Played:"));
            summaryPanel.add(new JLabel(String.valueOf(gamesPlayed)));
            summaryPanel.add(new JLabel("Games Won:"));
            summaryPanel.add(new JLabel(String.valueOf(gamesWon)));
            summaryPanel.add(new JLabel("Win Rate:"));
            summaryPanel.add(new JLabel(String.format("%.1f%%", winRate)));
            summaryPanel.add(new JLabel("Average Time:"));
            summaryPanel.add(new JLabel(String.format("%.1f seconds", avgTime)));
            
            // Create game history list
            DefaultListModel<String> listModel = new DefaultListModel<>();
            for (GameStatistic stat : stats) {
                listModel.addElement(stat.toString());
            }
            JList<String> historyList = new JList<>(listModel);
            JScrollPane scrollPane = new JScrollPane(historyList);
            scrollPane.setPreferredSize(new Dimension(400, 200));
            
            // Combine in a panel
            JPanel difficultyPanel = new JPanel(new BorderLayout(10, 10));
            difficultyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            difficultyPanel.add(summaryPanel, BorderLayout.NORTH);
            difficultyPanel.add(scrollPane, BorderLayout.CENTER);
            
            tabbedPane.addTab(difficulty, difficultyPanel);
        }
        
        // Show in a dialog
        JDialog dialog = new JDialog(this, "Game Statistics", true);
        dialog.setContentPane(tabbedPane);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showInstructions() {
        String instructions = "How to Play:\n" +
                             "- Left-click on a cell to reveal it.\n" +
                             "- Right-click on a cell to flag it as a potential mine.\n" +
                             "- Use the 'Hint' button or Ctrl+H to get a hint (reveals a safe cell).\n" +
                             "- Use Auto-Solve (Ctrl+A) to let the computer solve the game.\n" +
                             "- Use Auto-Flag (Ctrl+F) to automatically flag obvious mines.\n" +
                             "- Save your game with Ctrl+S and load it with Ctrl+L.\n" +
                             "- Use F2 to start a new game.\n" +
                             "- Use F1 to view these instructions.";
        JOptionPane.showMessageDialog(this, instructions, "Instructions", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showTips() {
        String tips = "Minesweeper Tips & Strategies:\n\n" +
                     "1. Start with a corner or edge - they have fewer adjacent cells.\n\n" +
                     "2. Look for patterns:\n" +
                     "   - If a '1' is next to a flagged mine, all other adjacent cells are safe.\n" +
                     "   - If a number equals the count of unflagged cells around it, all those cells are mines.\n\n" +
                     "3. Use the process of elimination between adjacent numbered cells.\n\n" +
                     "4. When stuck, use the Hint feature or try a calculated guess.\n\n" +
                     "5. Flag mines to keep track of them and reduce the chance of accidental clicks.\n\n" +
                     "6. Use Auto-Flag to automatically mark obvious mines.";
        
        JTextArea textArea = new JTextArea(tips);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Tips & Strategies", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String aboutText = "Minesweeper\n" +
                          "Version 2.0\n" +
                          "Enhanced with multiple themes, auto-solve, statistics, and more!\n" +
                          "Developed by [Your Name]";
        JOptionPane.showMessageDialog(this, aboutText, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showCustomDifficultyDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        
        // Set minimum values for board dimensions
        final int MIN_ROWS = 5;
        final int MIN_COLS = 5;
        final int MIN_MINES = 1;
        
        SpinnerNumberModel rowModel = new SpinnerNumberModel(customRows, MIN_ROWS, MAX_ROWS, 1);
        SpinnerNumberModel colModel = new SpinnerNumberModel(customCols, MIN_COLS, MAX_COLS, 1);
        SpinnerNumberModel mineModel = new SpinnerNumberModel(customMines, MIN_MINES, MAX_MINES, 1);
        
        JSpinner rowSpinner = new JSpinner(rowModel);
        JSpinner colSpinner = new JSpinner(colModel);
        JSpinner mineSpinner = new JSpinner(mineModel);
        
        // Add editor formatting for better user experience
        JSpinner.NumberEditor rowEditor = new JSpinner.NumberEditor(rowSpinner, "#");
        JSpinner.NumberEditor colEditor = new JSpinner.NumberEditor(colSpinner, "#");
        JSpinner.NumberEditor mineEditor = new JSpinner.NumberEditor(mineSpinner, "#");
        rowSpinner.setEditor(rowEditor);
        colSpinner.setEditor(colEditor);
        mineSpinner.setEditor(mineEditor);
        
        panel.add(new JLabel("Rows:"));
        panel.add(rowSpinner);
        panel.add(new JLabel("Columns:"));
        panel.add(colSpinner);
        panel.add(new JLabel("Mines:"));
        panel.add(mineSpinner);
        
        // Add a note about limitations
        JLabel noteLabel = new JLabel("<html><small>Note: At least 9 safe cells required</small></html>");
        noteLabel.setForeground(Color.GRAY);
        panel.add(noteLabel);
        panel.add(new JLabel()); // Empty cell for grid alignment
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Custom Difficulty", 
                                                 JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            customRows = (int) rowSpinner.getValue();
            customCols = (int) colSpinner.getValue();
            customMines = (int) mineSpinner.getValue();
            
            // Validate that mines don't exceed cells - 9 (need at least 9 safe cells for first click)
            int maxMines = customRows * customCols - 9;
            if (maxMines < 1) {
                // Board too small for any mines
                JOptionPane.showMessageDialog(this, 
                    "Board too small for mines. Please increase board size.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                difficultyComboBox.setSelectedItem("Beginner");
                return;
            }
            
            if (customMines > maxMines) {
                customMines = maxMines;
                JOptionPane.showMessageDialog(this, 
                    "Too many mines! Reduced to " + customMines + " mines.\n" +
                    "(Board size: " + customRows + "×" + customCols + " = " + (customRows * customCols) + " cells)", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
            
            startNewGame();
        } else {
            // User canceled, revert to Beginner
            difficultyComboBox.setSelectedItem("Beginner");
        }
    }

    private void startNewGame() {
        if (timer.isRunning()) {
            timer.stop();
        }
        secondsElapsed = 0;
        timerLabel.setText("Time: 0");
        firstClick = true;
        smileyButton.setText(smileyNormal);

        String difficulty = (String) difficultyComboBox.getSelectedItem();
        int rows, cols, mines;

        switch (difficulty) {
            case "Intermediate":
                rows = INTERMEDIATE_ROWS;
                cols = INTERMEDIATE_COLS;
                mines = INTERMEDIATE_MINES;
                break;
            case "Expert":
                rows = EXPERT_ROWS;
                cols = EXPERT_COLS;
                mines = EXPERT_MINES;
                break;
            case "Custom":
                rows = customRows;
                cols = customCols;
                mines = customMines;
                break;
            default: // Beginner
                rows = BEGINNER_ROWS;
                cols = BEGINNER_COLS;
                mines = BEGINNER_MINES;
                break;
        }

        board = new Board(rows, cols, mines);
        mineCountLabel.setText("Mines: " + mines);
        statusLabel.setText("Click a square to start!");

        setupBoardPanel();
        pack();
        setMinimumSize(new Dimension(Math.max(350, cols * 30), Math.max(200, rows * 30 + 100)));
        setLocationRelativeTo(null);
    }

    private void setupBoardPanel() {
        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(board.getRows(), board.getCols(), 2, 2));
        boardPanel.setBackground(currentBorderColor);

        Cell[][] cells = board.getCells();
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                Cell cell = cells[i][j];
                final int row = i;
                final int col = j;

                // Enhance cell appearance
                cell.setFont(boardFont);
                cell.setBackground(currentCellColor);
                cell.setOpaque(true);
                cell.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(currentBorderColor, 1), // Outer border
                    new EmptyBorder(2, 2, 2, 2) // Inner padding
                ));
                cell.setHorizontalAlignment(JLabel.CENTER);
                cell.setVerticalAlignment(JLabel.CENTER);

                // Add hover effect
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (!board.isCellRevealed(row, col) && !board.isCellFlagged(row, col)) {
                            cell.setBackground(currentCellColor.brighter());
                        }
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (!board.isCellRevealed(row, col) && !board.isCellFlagged(row, col)) {
                            cell.setBackground(currentCellColor);
                        }
                    }
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (board.isGameOver()) {
                            return;
                        }
                        if (SwingUtilities.isLeftMouseButton(e)) {
                            handleLeftClick(row, col);
                        } else if (SwingUtilities.isRightMouseButton(e)) {
                            handleRightClick(row, col);
                        }
                    }
                });

                // Custom rendering for mines/flags (if Cell supports setText/icon)
                // This assumes Cell is a JLabel or similar
                cell.setRenderer((revealed, flagged, mine, adjacent) -> {
                    if (revealed) {
                        cell.setBackground(currentCellRevealedColor);
                        cell.setBorder(BorderFactory.createLineBorder(currentBorderColor.darker(), 1)); // Deeper border for revealed cells
                        if (mine) {
                            cell.setText("\uD83D\uDCA3"); // 💣
                            cell.setForeground(mineColor);
                        } else if (adjacent > 0) {
                            cell.setText(String.valueOf(adjacent));
                            switch (adjacent) {
                                case 1: cell.setForeground(textColor1); break;
                                case 2: cell.setForeground(textColor2); break;
                                case 3: cell.setForeground(textColor3); break;
                                case 4: cell.setForeground(textColor4); break;
                                case 5: cell.setForeground(textColor5); break;
                                case 6: cell.setForeground(textColor6); break;
                                case 7: cell.setForeground(textColor7); break;
                                case 8: cell.setForeground(textColor8); break;
                            }
                        } else {
                            cell.setText("");
                        }
                    } else {
                        cell.setBackground(currentCellColor);
                        if (flagged) {
                            cell.setText("\uD83D\uDEA9"); // 🚩
                            cell.setForeground(flagColor);
                            cell.setBackground(currentCellColor.darker()); // Darker background for flagged cells
                        } else {
                            cell.setText("");
                        }
                        cell.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(currentBorderColor, 1), // Outer border
                            new EmptyBorder(2, 2, 2, 2) // Inner padding
                        ));
                    }
                    
                    // Show mines in cheat mode
                    if (cheatModeEnabled && mine && !revealed) {
                        cell.setText("\uD83D\uDCA3"); // 💣
                        cell.setForeground(mineColor);
                    }
                });

                boardPanel.add(cell);
            }
        }

        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void handleLeftClick(int row, int col) {
        if (firstClick) {
            board.placeMines(row, col);
            timer.start();
            firstClick = false;
        }

        board.revealCell(row, col);
        updateBoardGUI(); // Update the entire board after a click

        if (board.isGameOver()) {
            timer.stop();
            if (board.isGameWon()) {
                statusLabel.setText("Congratulations! You won!");
                smileyButton.setText(smileyWin);
                // Reveal all mines with flags if won
                for (int i = 0; i < board.getRows(); i++) {
                    for (int j = 0; j < board.getCols(); j++) {
                        Cell cell = board.getCells()[i][j];
                        if (cell.isMine() && !cell.isFlagged()) {
                            cell.setFlagged(true); // Visually flag remaining mines
                            // No need to call updateCellAppearance here, updateBoardGUI will handle it
                        }
                    }
                }
                // Save high score and statistics
                String difficulty = (String) difficultyComboBox.getSelectedItem();
                if (!highScores.containsKey(difficulty) || highScores.get(difficulty) > secondsElapsed) {
                    highScores.put(difficulty, secondsElapsed);
                    saveHighScores();
                    JOptionPane.showMessageDialog(this, "New high score for " + difficulty + "!", "Congratulations", JOptionPane.INFORMATION_MESSAGE);
                }
                
                // Add to statistics
                addStatistic(difficulty, secondsElapsed, true);
            } else {
                statusLabel.setText("Game Over! You hit a mine.");
                smileyButton.setText(smileyLose);
                // Reveal all mines
                for (int i = 0; i < board.getRows(); i++) {
                    for (int j = 0; j < board.getCols(); j++) {
                        Cell cell = board.getCells()[i][j];
                        if (cell.isMine() && !cell.isRevealed()) {
                            cell.setRevealed(true);
                            // No need to call updateCellAppearance here, updateBoardGUI will handle it
                        }
                    }
                }
                
                // Add to statistics
                String difficulty = (String) difficultyComboBox.getSelectedItem();
                addStatistic(difficulty, secondsElapsed, false);
                }
            }
            updateBoardGUI(); // Final update to show all changes
        }
// Remove extra closing brace

    private void handleRightClick(int row, int col) {
        board.toggleFlag(row, col);
        // Update mine count display after toggling flag
        updateBoardGUI();
    }

    private void updateBoardGUI() {
        Cell[][] cells = board.getCells();
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                cells[i][j].updateRender();
            }
        }
        mineCountLabel.setText("Mines: " + (board.getNumMines() - board.getFlagCount()));
        boardPanel.repaint();
    } // End of updateBoardGUI method

    private void autoSolve() {
        if (board.isGameOver() || firstClick) {
            return; // Can't auto-solve before first click or after game over
        }
        
        statusLabel.setText("Auto-solving in progress...");
        
        // Create a timer to make moves every 300ms for visual effect
        javax.swing.Timer solveTimer = new javax.swing.Timer(300, null);
        solveTimer.addActionListener(new ActionListener() {
            private boolean madeProgress = true;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!madeProgress || board.isGameOver()) {
                    solveTimer.stop();
                    if (!board.isGameOver()) {
                        statusLabel.setText("Auto-solve could not make further progress. Try using hints.");
                    }
                    return;
                }
                
                madeProgress = false;
                
                // First, try to flag obvious mines
                if (autoFlagSafeCells()) {
                    madeProgress = true;
                }
                
                // Then, try to reveal safe cells
                Cell[][] cells = board.getCells();
                for (int i = 0; i < board.getRows() && !board.isGameOver(); i++) {
                    for (int j = 0; j < board.getCols() && !board.isGameOver(); j++) {
                        Cell cell = cells[i][j];
                        if (cell.isRevealed() && cell.getAdjacentMines() > 0) {
                            // Count flagged cells around this cell
                            int flaggedCount = 0;
                            int unrevealed = 0;
                            List<Cell> unrevealedCells = new ArrayList<>();
                            
                            for (int r = Math.max(0, i - 1); r <= Math.min(board.getRows() - 1, i + 1); r++) {
                                for (int c = Math.max(0, j - 1); c <= Math.min(board.getCols() - 1, j + 1); c++) {
                                    if (r == i && c == j) continue;
                                    
                                    Cell adjacent = cells[r][c];
                                    if (adjacent.isFlagged()) {
                                        flaggedCount++;
                                    } else if (!adjacent.isRevealed()) {
                                        unrevealed++;
                                        unrevealedCells.add(adjacent);
                                    }
                                }
                            }
                            
                            // If flagged count equals adjacent mines, all other cells are safe
                            if (flaggedCount == cell.getAdjacentMines() && unrevealed > 0) {
                                for (Cell safeCell : unrevealedCells) {
                                    handleLeftClick(safeCell.getRow(), safeCell.getCol());
                                    madeProgress = true;
                                    return; // Make one move at a time for visual effect
                                }
                            }
                        }
                    }
                }
                
                // If no obvious moves, try a safe guess
                if (!madeProgress && !board.isGameOver()) {
                    provideHint();
                    madeProgress = true;
                }
            }
        });
        
        solveTimer.start();
    }
    
    private boolean autoFlagSafeCells() {
        boolean flaggedAny = false;
        Cell[][] cells = board.getCells();
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                Cell cell = cells[i][j];
                if (cell.isRevealed() && cell.getAdjacentMines() > 0) {
                    // Count unrevealed cells and already flagged cells
                    int unrevealed = 0;
                    int flagged = 0;
                    List<Cell> unrevealedCells = new ArrayList<>();
                    
                    for (int r = Math.max(0, i - 1); r <= Math.min(board.getRows() - 1, i + 1); r++) {
                        for (int c = Math.max(0, j - 1); c <= Math.min(board.getCols() - 1, j + 1); c++) {
                            if (r == i && c == j) continue;
                            
                            Cell adjacent = cells[r][c];
                            if (!adjacent.isRevealed()) {
                                if (adjacent.isFlagged()) {
                                    flagged++;
                                } else {
                                    unrevealed++;
                                    unrevealedCells.add(adjacent);
                                }
                            }
                        }
                    }
                    
                    // If unrevealed count equals remaining mines, all are mines
                    if (unrevealed > 0 && unrevealed == cell.getAdjacentMines() - flagged) {
                        for (Cell mineCell : unrevealedCells) {
                            if (!mineCell.isFlagged()) {
                                handleRightClick(mineCell.getRow(), mineCell.getCol());
                                flaggedAny = true;
                            }
                        }
                    }
                }
            }
        }
        
        if (flaggedAny) {
            statusLabel.setText("Auto-flagged some mines!");
        }
        
        return flaggedAny;
    }
    
    private void saveGame() {
        if (firstClick) {
            JOptionPane.showMessageDialog(this, "Cannot save game before first move!", 
                                         "Save Game", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Don't save if game is already over
        if (board.isGameOver() || board.isGameWon()) {
            JOptionPane.showMessageDialog(this, "Cannot save a completed game!", 
                                         "Save Game", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVED_GAME_FILE))) {
            // Save game state
            Map<String, Object> gameState = new HashMap<>();
            gameState.put("board", board);
            gameState.put("secondsElapsed", secondsElapsed);
            gameState.put("difficulty", difficultyComboBox.getSelectedItem());
            gameState.put("theme", currentTheme);
            
            oos.writeObject(gameState);
            statusLabel.setText("Game saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving game: " + e.getMessage(), 
                                         "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadGame() {
        // Check if saved game file exists
        File savedGameFile = new File(SAVED_GAME_FILE);
        if (!savedGameFile.exists()) {
            JOptionPane.showMessageDialog(this, "No saved game found!", 
                                         "Load Game", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVED_GAME_FILE))) {
            @SuppressWarnings("unchecked")
            Map<String, Object> gameState = (Map<String, Object>) ois.readObject();
            
            // Restore game state
            board = (Board) gameState.get("board");
            secondsElapsed = (int) gameState.get("secondsElapsed");
            String savedDifficulty = (String) gameState.get("difficulty");
            String savedTheme = (String) gameState.get("theme");
            
            // Update UI
            difficultyComboBox.setSelectedItem(savedDifficulty);
            timerLabel.setText("Time: " + secondsElapsed);
            firstClick = false;
            
            // Stop any existing timer before starting a new one
            if (timer.isRunning()) {
                timer.stop();
            }
            
            // Apply theme before setting up board panel
            setTheme(savedTheme);
            
            // Setup board panel and update mine count
            setupBoardPanel();
            updateBoardGUI();
            
            // Start timer only if game is not over
            if (!board.isGameOver() && !board.isGameWon()) {
                timer.start();
            }
            
            statusLabel.setText("Game loaded successfully!");
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error loading game: " + e.getMessage(), 
                                         "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            MinesweeperGUI gui = new MinesweeperGUI();
            gui.setVisible(true);
        });
    }
}