package com.madhu.snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.sound.sampled.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 640;
    static final int SCREEN_HEIGHT = 640;
    static final int UNIT_SIZE = 40;   
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 120;

    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];

    int bodyParts = 5;
    int applesEaten;
    int fruitX;
    int fruitY;
    char direction = 'R';
    boolean running = false;
    boolean showMenu = true;
    boolean soundEnabled = true;
    boolean isNewHighScore = false;

    Timer timer;
    Random random;

    JButton restartButton;
    JButton settingsButton;
    JButton leaderboardButton;
    JPanel menuPanel;
    JPanel settingsPanel;
    JPanel leaderboardPanel;
    
    String currentUsername;
    int previousHighScore;
    
    // Theme variables
    String currentTheme = "CLASSIC";
    int currentFruitType = 0;
    
    // Theme colors
    private Color backgroundColor;
    private Color snakeHeadColor;
    private Color snakeBodyColor;
    private Color[] fruitColors;
    private String[] fruitNames = {"Apple", "Cherry", "Orange", "Banana"};
    
    // Confetti variables
    private List<Confetti> confettiList = new ArrayList<>();
    private Timer confettiTimer;
    private boolean showingConfetti = false;

    public GamePanel(String username) {
        this.currentUsername = username;
        this.previousHighScore = DataManager.getUserHighScore(username);
        
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setFocusable(true);
        this.setLayout(null);
        this.addKeyListener(new MyKeyAdapter());

        initializeThemes();
        createMenuPanel();
        createRestartButton();
        createSettingsButton();
        createLeaderboardButton();
        createSettingsPanel();
        createLeaderboardPanel();
    }

    private void initializeThemes() {
        fruitColors = new Color[]{
            new Color(220, 20, 60),
            new Color(139, 0, 0),
            new Color(255, 140, 0),
            new Color(255, 255, 0)
        };
        setTheme("CLASSIC");
    }

    private void setTheme(String theme) {
        currentTheme = theme;
        switch (theme) {
            case "CLASSIC":
                backgroundColor = Color.BLACK;
                snakeHeadColor = new Color(34, 139, 34);
                snakeBodyColor = new Color(0, 100, 0);
                break;
            case "FOREST":
                backgroundColor = new Color(20, 40, 20);
                snakeHeadColor = new Color(0, 255, 127);
                snakeBodyColor = new Color(46, 139, 87);
                break;
            case "OCEAN":
                backgroundColor = new Color(0, 20, 40);
                snakeHeadColor = new Color(64, 224, 208);
                snakeBodyColor = new Color(72, 209, 204);
                break;
            case "NEON":
                backgroundColor = Color.BLACK;
                snakeHeadColor = new Color(0, 255, 0);
                snakeBodyColor = new Color(0, 200, 0);
                break;
            case "MIDNIGHT":
                backgroundColor = new Color(10, 10, 30);
                snakeHeadColor = new Color(173, 216, 230);
                snakeBodyColor = new Color(100, 149, 237);
                break;
        }
    }

    private void createMenuPanel() {
        menuPanel = new JPanel();
        menuPanel.setBounds(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        menuPanel.setBackground(new Color(20, 20, 20));
        menuPanel.setLayout(null);

        JLabel titleLabel = new JLabel("SNAKE GAME");
        titleLabel.setBounds(120, 80, 400, 80);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 60));
        titleLabel.setForeground(new Color(0, 255, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        menuPanel.add(titleLabel);
        
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUsername + "!");
        welcomeLabel.setBounds(120, 160, 400, 30);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        menuPanel.add(welcomeLabel);

        JLabel themeLabel = new JLabel("Choose Your Theme:");
        themeLabel.setBounds(180, 210, 300, 30);
        themeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        themeLabel.setForeground(Color.WHITE);
        menuPanel.add(themeLabel);

        String[] themes = {"CLASSIC", "FOREST", "OCEAN", "NEON", "MIDNIGHT"};
        Color[] buttonColors = {
            new Color(34, 139, 34),
            new Color(46, 139, 87),
            new Color(72, 209, 204),
            new Color(0, 255, 0),
            new Color(173, 216, 230)
        };

        int buttonY = 255;
        for (int i = 0; i < themes.length; i++) {
            JButton themeButton = new JButton(themes[i]);
            themeButton.setBounds(220, buttonY, 200, 45);
            themeButton.setFont(new Font("Arial", Font.BOLD, 18));
            themeButton.setBackground(buttonColors[i]);
            themeButton.setForeground(Color.BLACK);
            themeButton.setFocusPainted(false);
            themeButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            
            final String themeName = themes[i];
            themeButton.addActionListener(e -> {
                setTheme(themeName);
                menuPanel.setVisible(false);
                showMenu = false;
                startGame();
                requestFocusInWindow();
            });
            
            menuPanel.add(themeButton);
            buttonY += 55;
        }

        this.add(menuPanel);
    }

    private void createLeaderboardButton() {
        leaderboardButton = new JButton("🏆");
        leaderboardButton.setBounds(10, 10, 50, 50);
        leaderboardButton.setFont(new Font("Arial", Font.BOLD, 24));
        leaderboardButton.setBackground(new Color(255, 215, 0));
        leaderboardButton.setForeground(Color.BLACK);
        leaderboardButton.setFocusPainted(false);
        leaderboardButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        leaderboardButton.addActionListener(e -> {
            leaderboardPanel.setVisible(true);
            updateLeaderboard();
            if (running) {
                timer.stop();
            }
        });
        this.add(leaderboardButton);
    }

    private void createSettingsButton() {
        settingsButton = new JButton("⚙");
        settingsButton.setBounds(SCREEN_WIDTH - 60, 10, 50, 50);
        settingsButton.setFont(new Font("Arial", Font.BOLD, 24));
        settingsButton.setBackground(new Color(50, 50, 50));
        settingsButton.setForeground(Color.WHITE);
        settingsButton.setFocusPainted(false);
        settingsButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        settingsButton.addActionListener(e -> {
            settingsPanel.setVisible(true);
            if (running) {
                timer.stop();
            }
        });
        this.add(settingsButton);
    }

    private void createSettingsPanel() {
        settingsPanel = new JPanel();
        settingsPanel.setBounds(170, 150, 300, 250);
        settingsPanel.setBackground(new Color(40, 40, 40));
        settingsPanel.setLayout(null);
        settingsPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        settingsPanel.setVisible(false);

        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setBounds(90, 20, 120, 30);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        settingsPanel.add(titleLabel);

        JLabel soundLabel = new JLabel("Sound:");
        soundLabel.setBounds(50, 80, 100, 30);
        soundLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        soundLabel.setForeground(Color.WHITE);
        settingsPanel.add(soundLabel);

        JToggleButton soundToggle = new JToggleButton(soundEnabled ? "ON" : "OFF");
        soundToggle.setBounds(150, 80, 100, 35);
        soundToggle.setSelected(soundEnabled);
        soundToggle.setFont(new Font("Arial", Font.BOLD, 16));
        soundToggle.setBackground(soundEnabled ? new Color(0, 200, 0) : new Color(200, 0, 0));
        soundToggle.setForeground(Color.WHITE);
        soundToggle.setFocusPainted(false);
        soundToggle.addActionListener(e -> {
            soundEnabled = !soundEnabled;
            soundToggle.setText(soundEnabled ? "ON" : "OFF");
            soundToggle.setBackground(soundEnabled ? new Color(0, 200, 0) : new Color(200, 0, 0));
        });
        settingsPanel.add(soundToggle);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(90, 170, 120, 40);
        closeButton.setFont(new Font("Arial", Font.BOLD, 16));
        closeButton.setBackground(new Color(0, 150, 255));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> {
            settingsPanel.setVisible(false);
            if (!showMenu && running) {
                timer.start();
                requestFocusInWindow();
            }
        });
        settingsPanel.add(closeButton);

        this.add(settingsPanel);
    }

    private void createLeaderboardPanel() {
        leaderboardPanel = new JPanel();
        leaderboardPanel.setBounds(70, 50, 500, 540);
        leaderboardPanel.setBackground(new Color(30, 30, 30));
        leaderboardPanel.setLayout(null);
        leaderboardPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 3));
        leaderboardPanel.setVisible(false);

        JLabel titleLabel = new JLabel("🏆 LEADERBOARD 🏆");
        titleLabel.setBounds(80, 20, 340, 40);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        leaderboardPanel.add(titleLabel);

        JTextArea scoresArea = new JTextArea();
        scoresArea.setEditable(false);
        scoresArea.setBackground(new Color(20, 20, 20));
        scoresArea.setForeground(Color.WHITE);
        scoresArea.setFont(new Font("Courier New", Font.PLAIN, 14));
        scoresArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(scoresArea);
        scrollPane.setBounds(20, 80, 460, 380);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        leaderboardPanel.add(scrollPane);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(190, 480, 120, 40);
        closeButton.setFont(new Font("Arial", Font.BOLD, 16));
        closeButton.setBackground(new Color(255, 215, 0));
        closeButton.setForeground(Color.BLACK);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> {
            leaderboardPanel.setVisible(false);
            if (!showMenu && running) {
                timer.start();
                requestFocusInWindow();
            }
        });
        leaderboardPanel.add(closeButton);

        this.add(leaderboardPanel);
    }

    private void updateLeaderboard() {
        JScrollPane scrollPane = (JScrollPane) leaderboardPanel.getComponent(1);
        JViewport viewport = scrollPane.getViewport();
        JTextArea scoresArea = (JTextArea) viewport.getView();
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-15s %-8s %-10s %-15s%n", 
            "Rank", "Player", "Score", "Theme", "Date"));
        sb.append("─".repeat(65)).append("\n");
        
        List<ScoreEntry> scores = DataManager.getTopScores(50);
        for (int i = 0; i < scores.size(); i++) {
            ScoreEntry entry = scores.get(i);
            String rank = (i + 1) + ".";
            sb.append(String.format("%-4s %-15s %-8d %-10s %-15s%n",
                rank,
                entry.getUsername().length() > 15 ? 
                    entry.getUsername().substring(0, 12) + "..." : entry.getUsername(),
                entry.getScore(),
                entry.getTheme(),
                entry.getFormattedDateTime()));
        }
        
        if (scores.isEmpty()) {
            sb.append("\n         No scores yet. Be the first to play!");
        }
        
        scoresArea.setText(sb.toString());
    }

    private void createRestartButton() {
        restartButton = new JButton("Restart");
        restartButton.setBounds(260, 450, 120, 40);
        restartButton.setFocusPainted(false);
        restartButton.setFont(new Font("Arial", Font.BOLD, 16));
        restartButton.setBackground(new Color(0, 255, 0));
        restartButton.setForeground(Color.BLACK);
        restartButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        restartButton.setVisible(false);

        restartButton.addActionListener(e -> restartGame());
        this.add(restartButton);
    }

    private void playEatSound() {
        if (!soundEnabled) return;
        
        new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(format);
                line.start();

                byte[] buffer = new byte[4410];
                for (int i = 0; i < buffer.length; i++) {
                    double angle = i / (44100.0 / 800.0) * 2.0 * Math.PI;
                    buffer[i] = (byte) (Math.sin(angle) * 127.0 * Math.exp(-i / 2000.0));
                }

                line.write(buffer, 0, buffer.length);
                line.drain();
                line.close();
            } catch (Exception e) {
            }
        }).start();
    }

    public void startGame() {
        bodyParts = 5;
        applesEaten = 0;
        direction = 'R';
        running = true;
        isNewHighScore = false;
        showingConfetti = false;
        confettiList.clear();

        for (int i = 0; i < x.length; i++) {
            x[i] = 0;
            y[i] = 0;
        }

        newFruit();
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void restartGame() {
        restartButton.setVisible(false);
        showMenu = true;
        menuPanel.setVisible(true);
        stopConfetti();
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(backgroundColor);
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        if (!showMenu && running) {
            g.setColor(new Color(backgroundColor.getRed() + 10, 
                                 backgroundColor.getGreen() + 10, 
                                 backgroundColor.getBlue() + 10));
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
            }

            drawFruit(g);

            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(snakeHeadColor);
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 15, 15);
                    
                    if (currentTheme.equals("NEON")) {
                        g.setColor(new Color(0, 255, 0, 100));
                        g.fillRoundRect(x[i] - 2, y[i] - 2, UNIT_SIZE + 4, UNIT_SIZE + 4, 17, 17);
                    }
                    
                    g.setColor(Color.WHITE);
                    int eyeSize = 8;
                    int eyeOffset = 10;
                    
                    if (direction == 'R') {
                        g.fillOval(x[i] + 20, y[i] + eyeOffset, eyeSize, eyeSize);
                        g.fillOval(x[i] + 20, y[i] + UNIT_SIZE - eyeOffset - eyeSize, eyeSize, eyeSize);
                    } else if (direction == 'L') {
                        g.fillOval(x[i] + 12, y[i] + eyeOffset, eyeSize, eyeSize);
                        g.fillOval(x[i] + 12, y[i] + UNIT_SIZE - eyeOffset - eyeSize, eyeSize, eyeSize);
                    } else if (direction == 'U') {
                        g.fillOval(x[i] + eyeOffset, y[i] + 12, eyeSize, eyeSize);
                        g.fillOval(x[i] + UNIT_SIZE - eyeOffset - eyeSize, y[i] + 12, eyeSize, eyeSize);
                    } else if (direction == 'D') {
                        g.fillOval(x[i] + eyeOffset, y[i] + 20, eyeSize, eyeSize);
                        g.fillOval(x[i] + UNIT_SIZE - eyeOffset - eyeSize, y[i] + 20, eyeSize, eyeSize);
                    }
                } else {
                    float ratio = (float) i / bodyParts;
                    int r = (int) (snakeBodyColor.getRed() * (1 - ratio * 0.3));
                    int gr = (int) (snakeBodyColor.getGreen() * (1 - ratio * 0.3));
                    int b = (int) (snakeBodyColor.getBlue() * (1 - ratio * 0.3));
                    g.setColor(new Color(r, gr, b));
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 12, 12);
                    
                    g.setColor(snakeBodyColor.darker());
                    g2d.setStroke(new BasicStroke(2));
                    g.drawRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 12, 12);
                }
            }

            drawScorePanel(g);

        } else if (!showMenu && !running) {
            if (showingConfetti) {
                drawConfetti(g);
            }
            gameOver(g);
        }
    }

    private void drawFruit(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        Color fruitColor = fruitColors[currentFruitType];
        
        switch (currentFruitType) {
            case 0:
                g.setColor(fruitColor);
                g.fillOval(fruitX, fruitY + 5, UNIT_SIZE, UNIT_SIZE - 5);
                g.setColor(new Color(139, 69, 19));
                g.fillRect(fruitX + UNIT_SIZE / 2 - 2, fruitY, 4, 8);
                g.setColor(new Color(34, 139, 34));
                g.fillOval(fruitX + UNIT_SIZE / 2 + 5, fruitY - 2, 10, 8);
                break;
                
            case 1:
                g.setColor(fruitColor);
                g.fillOval(fruitX + 5, fruitY + 10, 15, 15);
                g.fillOval(fruitX + 20, fruitY + 10, 15, 15);
                g.setColor(new Color(139, 69, 19));
                g2d.setStroke(new BasicStroke(2));
                g.drawLine(fruitX + 12, fruitY + 10, fruitX + 20, fruitY);
                g.drawLine(fruitX + 27, fruitY + 10, fruitX + 20, fruitY);
                break;
                
            case 2:
                g.setColor(fruitColor);
                g.fillOval(fruitX, fruitY, UNIT_SIZE, UNIT_SIZE);
                g.setColor(new Color(255, 200, 100));
                g.fillOval(fruitX + 8, fruitY + 8, 12, 12);
                break;
                
            case 3:
                g.setColor(fruitColor);
                g2d.setStroke(new BasicStroke(15));
                int[] xPoints = {fruitX + 10, fruitX + 15, fruitX + 25, fruitX + 30};
                int[] yPoints = {fruitY + 10, fruitY + 20, fruitY + 25, fruitY + 20};
                g.drawPolyline(xPoints, yPoints, 4);
                g.setColor(new Color(139, 69, 19));
                g.fillOval(fruitX + 12, fruitY + 18, 5, 5);
                g.fillOval(fruitX + 22, fruitY + 22, 4, 4);
                break;
        }
        
        if (currentTheme.equals("NEON")) {
            g.setColor(new Color(fruitColor.getRed(), fruitColor.getGreen(), fruitColor.getBlue(), 80));
            g.fillOval(fruitX - 5, fruitY - 5, UNIT_SIZE + 10, UNIT_SIZE + 10);
        }
    }

    private void drawScorePanel(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(10, 10, 250, 60, 15, 15);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.drawString("Score: " + applesEaten, 25, 38);
        
        g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g.drawString("Fruit: " + fruitNames[currentFruitType], 25, 58);
        
        g.setColor(snakeHeadColor);
        g.fillRoundRect(SCREEN_WIDTH - 160, 10, 150, 35, 10, 10);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString(currentTheme, SCREEN_WIDTH - 140, 33);
    }

    public void newFruit() {
        fruitX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        fruitY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
        currentFruitType = random.nextInt(4);
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U': y[0] -= UNIT_SIZE; break;
            case 'D': y[0] += UNIT_SIZE; break;
            case 'L': x[0] -= UNIT_SIZE; break;
            case 'R': x[0] += UNIT_SIZE; break;
        }
    }

    public void checkApple() {
        if (x[0] == fruitX && y[0] == fruitY) {
            bodyParts++;
            applesEaten++;
            playEatSound();
            
            // Check for new high score
            if (applesEaten > previousHighScore && !isNewHighScore) {
                isNewHighScore = true;
            }
            
            newFruit();
        }
    }

    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }

        if (x[0] < 0 || x[0] >= SCREEN_WIDTH ||
            y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
            
            // Save score
            DataManager.addScore(currentUsername, applesEaten, currentTheme);
            
            // Show confetti if new high score
            if (isNewHighScore && applesEaten > 0) {
                startConfetti();
            }
            
            restartButton.setVisible(true);
        }
    }

    private void startConfetti() {
        showingConfetti = true;
        confettiList.clear();
        
        // Create confetti pieces
        for (int i = 0; i < 150; i++) {
            confettiList.add(new Confetti());
        }
        
        // Start confetti animation
        confettiTimer = new Timer(30, e -> {
            for (Confetti c : confettiList) {
                c.update();
            }
            repaint();
        });
        confettiTimer.start();
    }

    private void stopConfetti() {
        if (confettiTimer != null) {
            confettiTimer.stop();
        }
        showingConfetti = false;
        confettiList.clear();
    }

    private void drawConfetti(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        for (Confetti c : confettiList) {
            g2d.setColor(c.color);
            g2d.fillRect((int) c.x, (int) c.y, c.size, c.size);
        }
    }

    public void gameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        // Draw confetti behind text
        if (showingConfetti) {
            drawConfetti(g);
        }
        
        // Game Over text
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 70));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("GAME OVER", 
                (SCREEN_WIDTH - metrics.stringWidth("GAME OVER")) / 2 + 3,
                230 + 3);
        
        g.setColor(new Color(255, 0, 0));
        g.drawString("GAME OVER",
                (SCREEN_WIDTH - metrics.stringWidth("GAME OVER")) / 2,
                230);

        // New High Score message
        if (isNewHighScore) {
            g.setColor(new Color(255, 215, 0));
            g.setFont(new Font("Segoe UI", Font.BOLD, 36));
            metrics = getFontMetrics(g.getFont());
            String highScoreText = "🎉 NEW HIGH SCORE! 🎉";
            g.drawString(highScoreText,
                    (SCREEN_WIDTH - metrics.stringWidth(highScoreText)) / 2,
                    290);
        }

        // Score display
        g.setColor(snakeHeadColor);
        g.fillRoundRect(170, 320, 300, 60, 20, 20);
        
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 32));
        metrics = getFontMetrics(g.getFont());
        String scoreText = "Final Score: " + applesEaten;
        g.drawString(scoreText,
                (SCREEN_WIDTH - metrics.stringWidth(scoreText)) / 2,
                360);
        
        // Previous high score
        if (previousHighScore > 0 && !isNewHighScore) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            metrics = getFontMetrics(g.getFont());
            String prevHighText = "Your High Score: " + previousHighScore;
            g.drawString(prevHighText,
                    (SCREEN_WIDTH - metrics.stringWidth(prevHighText)) / 2,
                    395);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    if (direction != 'R') direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    if (direction != 'L') direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    if (direction != 'U') direction = 'D';
                    break;
            }
        }
    }
    
    // Confetti class for animation
    private class Confetti {
        float x, y;
        float speedY;
        float speedX;
        int size;
        Color color;
        
        public Confetti() {
            x = random.nextInt(SCREEN_WIDTH);
            y = -random.nextInt(SCREEN_HEIGHT);
            speedY = 2 + random.nextFloat() * 3;
            speedX = -2 + random.nextFloat() * 4;
            size = 8 + random.nextInt(8);
            
            Color[] colors = {
                new Color(255, 0, 0),
                new Color(0, 255, 0),
                new Color(0, 0, 255),
                new Color(255, 255, 0),
                new Color(255, 0, 255),
                new Color(0, 255, 255),
                new Color(255, 128, 0),
                new Color(255, 192, 203)
            };
            color = colors[random.nextInt(colors.length)];
        }
        
        public void update() {
            y += speedY;
            x += speedX;
            
            if (y > SCREEN_HEIGHT) {
                y = -20;
                x = random.nextInt(SCREEN_WIDTH);
            }
            
            if (x < 0 || x > SCREEN_WIDTH) {
                speedX = -speedX;
            }
        }
    }
}
