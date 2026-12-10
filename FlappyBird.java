import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.sound.sampled.*;

public class FlappyBird extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private GamePanel gamePanel;

    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private String currentDifficulty = "Medium";
    private int highScore = 0;

    // Sunset Arcade Theme Colors
    private final Color MENU_BG_TOP = new Color(45, 25, 75);
    private final Color MENU_BG_BOT = new Color(210, 85, 95);
    private final Color HUD_BG = new Color(34, 24, 58);
    private final Color ACCENT_CORAL = new Color(255, 110, 90);
    private final Color ACCENT_CREAM = new Color(255, 245, 220);

    public FlappyBird() {
        setTitle("Flappy Bird: Sunset Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        mainContainer.add(createMenuScreen(), "MENU");
        mainContainer.add(createGameScreen(), "GAME");

        add(mainContainer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ==========================================
    // INTRO / MAIN MENU SCREEN (GRADIENT DESIGN)
    // ==========================================
    private JPanel createMenuScreen() {
        JPanel menu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, MENU_BG_TOP, 0, getHeight(), MENU_BG_BOT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(55, 85, 55, 85));

        JLabel badgeLabel = new JLabel("ARCADE EDITION");
        badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badgeLabel.setForeground(ACCENT_CREAM);
        badgeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("FLAPPY BIRD");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 46));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Choose your flight difficulty");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(255, 225, 210));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(Box.createVerticalGlue());
        menu.add(badgeLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(titleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 8)));
        menu.add(subtitleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 35)));

        // 1D Array para sa difficulty modes
        String[] difficulties = {"Easy", "Medium", "Hard"};
        Color[] btnColors = {
            new Color(52, 180, 140),  // Teal Green
            new Color(245, 145, 65),  // Sunset Orange
            new Color(220, 65, 95)    // Crimson Pink
        };

        for (int i = 0; i < difficulties.length; i++) {
            String diff = difficulties[i];
            JButton btn = createStyledButton(diff.toUpperCase(), btnColors[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.addActionListener(e -> launchGame(diff));
            menu.add(btn);
            menu.add(Box.createRigidArea(new Dimension(0, 14)));
        }

        menu.add(Box.createVerticalGlue());

        JLabel controlsInfo = new JLabel("Press [SPACE] or [MOUSE CLICK] to Flap");
        controlsInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        controlsInfo.setForeground(ACCENT_CREAM);
        controlsInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(controlsInfo);

        return menu;
    }

    // ==========================================
    // GAME SCREEN (TOP HUD + GAME PANEL)
    // ==========================================
    private JPanel createGameScreen() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(HUD_BG);

        JPanel topHud = new JPanel(new BorderLayout(10, 10));
        topHud.setBackground(HUD_BG);
        topHud.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_CORAL),
            new EmptyBorder(10, 18, 10, 18)
        ));

        scoreLabel = new JLabel("SCORE: 0");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        scoreLabel.setForeground(ACCENT_CREAM);

        JPanel centerBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        centerBtns.setOpaque(false);

        JButton restartBtn = createSmallButton("Restart", new Color(85, 65, 130));
        restartBtn.addActionListener(e -> gamePanel.startNewGame(currentDifficulty));

        JButton menuBtn = createSmallButton("Menu", new Color(200, 70, 85));
        menuBtn.addActionListener(e -> {
            gamePanel.stopGame();
            cardLayout.show(mainContainer, "MENU");
        });

        centerBtns.add(restartBtn);
        centerBtns.add(menuBtn);

        highScoreLabel = new JLabel("BEST: 0");
        highScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        highScoreLabel.setForeground(ACCENT_CORAL);
        highScoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topHud.add(scoreLabel, BorderLayout.WEST);
        topHud.add(centerBtns, BorderLayout.CENTER);
        topHud.add(highScoreLabel, BorderLayout.EAST);

        gamePanel = new GamePanel();

        screen.add(topHud, BorderLayout.NORTH);
        screen.add(gamePanel, BorderLayout.CENTER);

        return screen;
    }

    private void launchGame(String difficulty) {
        currentDifficulty = difficulty;
        cardLayout.show(mainContainer, "GAME");
        gamePanel.startNewGame(difficulty);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 44));
        btn.setPreferredSize(new Dimension(230, 44));
        return btn;
    }

    private JButton createSmallButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setFocusable(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ==========================================
    // SOUND SYNTHESIZER (NO EXTERNAL WAV NEEDED)
    // ==========================================
    private void playPointSound() {
        Thread soundThread = new Thread(() -> {
            try {
                float sampleRate = 44100;
                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();

                // Two-tone retro coin chime (B5 -> E6)
                playTone(sdl, sampleRate, 987.77, 70);
                playTone(sdl, sampleRate, 1318.51, 140);

                sdl.drain();
                sdl.close();
            } catch (Exception ex) {
                // Ignore audio hardware errors if muted/unavailable
            }
        });
        soundThread.setDaemon(true);
        soundThread.start();
    }

    private void playTone(SourceDataLine sdl, float sampleRate, double freq, int durationMs) {
        int samples = (int) ((durationMs / 1000.0) * sampleRate);
        byte[] buf = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double angle = i / (sampleRate / freq) * 2.0 * Math.PI;
            buf[i] = (byte) (Math.sin(angle) * 60);
        }
        sdl.write(buf, 0, buf.length);
    }

    // ==========================================
    // INNER CLASS: GAME PANEL (GUI & LOGIC)
    // ==========================================
    class GamePanel extends JPanel {
        private final int WIDTH = 500;
        private final int HEIGHT = 560;
        private final int GROUND_HEIGHT = 60;
        private final int PIPE_WIDTH = 62;
        private final int PIPE_SPACING = 240;
        private final int PIPE_COUNT = 3;
        private final int PIXEL_SIZE = 4;

        // 1D Arrays para sa Pipes at Clouds
        private int[] pipeX = new int[PIPE_COUNT];
        private int[] pipeGapY = new int[PIPE_COUNT];
        private boolean[] pipePassed = new boolean[PIPE_COUNT];
        private int[] cloudX = {60, 220, 390};
        private int[] cloudY = {70, 120, 55};

        // 2D Array para sa Pixel-Art Bird Sprite (Red/Sunset Cardinal Theme)
        // 0=Empty, 1=Coral Red Body, 2=White Eye, 3=Black Pupil, 4=Gold Beak, 5=Cream Wing
        private final int[][] BIRD_SPRITE = {
            {0, 0, 1, 1, 1, 1, 1, 0, 0, 0},
            {0, 1, 1, 1, 1, 2, 2, 1, 0, 0},
            {1, 1, 5, 5, 1, 2, 3, 1, 0, 0},
            {1, 5, 5, 5, 1, 1, 1, 4, 4, 4},
            {1, 1, 5, 5, 1, 1, 1, 4, 4, 0},
            {0, 1, 1, 1, 1, 1, 1, 1, 0, 0},
            {0, 0, 1, 1, 1, 1, 0, 0, 0, 0}
        };

        // 1D Array ng mga kulay ng bird
        private final Color[] BIRD_COLORS = {
            null,
            new Color(255, 85, 85),   // 1: Coral Red
            Color.WHITE,              // 2: Eye
            Color.BLACK,              // 3: Pupil
            new Color(255, 205, 50),  // 4: Gold Beak
            new Color(255, 230, 180)  // 5: Cream Wing
        };

        private int birdX = 100;
        private int birdY = 220;
        private double birdVelocity = 0;
        private double gravity = 0.6;
        private double jumpStrength = -9.5;
        private int basePipeSpeed = 4;
        private int pipeSpeed = 4;
        private int pipeGap = 150;

        private int score = 0;
        private boolean isRunning = false;
        private boolean gameOver = false;
        private Timer gameTimer;
        private Random rand = new Random();

        public GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));

            InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();
            im.put(KeyStroke.getKeyStroke("SPACE"), "flap");
            am.put("flap", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    flap();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    flap();
                }
            });
        }

        private void flap() {
            if (isRunning && !gameOver) {
                birdVelocity = jumpStrength;
            }
        }

        public void stopGame() {
            isRunning = false;
            if (gameTimer != null) gameTimer.stop();
        }

        public void startNewGame(String difficulty) {
            stopGame();

            // MANDATORY STRUCTURE: switch statement
            switch (difficulty) {
                case "Easy":
                    basePipeSpeed = 3;
                    pipeGap = 175;
                    gravity = 0.5;
                    break;
                case "Medium":
                    basePipeSpeed = 4;
                    pipeGap = 150;
                    gravity = 0.6;
                    break;
                case "Hard":
                    basePipeSpeed = 6;
                    pipeGap = 125;
                    gravity = 0.7;
                    break;
                default:
                    basePipeSpeed = 4;
                    pipeGap = 150;
                    gravity = 0.6;
                    break;
            }
            pipeSpeed = basePipeSpeed;

            birdY = 220;
            birdVelocity = 0;
            score = 0;
            gameOver = false;
            scoreLabel.setText("SCORE: 0");

            for (int i = 0; i < PIPE_COUNT; i++) {
                pipeX[i] = WIDTH + (i * PIPE_SPACING);
                pipeGapY[i] = 80 + rand.nextInt(HEIGHT - GROUND_HEIGHT - pipeGap - 140);
                pipePassed[i] = false;
            }

            isRunning = true;
            gameTimer = new Timer(20, e -> updateGame());
            gameTimer.start();
            repaint();
        }

        private void updateGame() {
            if (!isRunning || gameOver) return;

            birdVelocity += gravity;
            birdY += (int) birdVelocity;

            // Move background clouds slowly
            for (int i = 0; i < cloudX.length; i++) {
                cloudX[i] -= 1;
                if (cloudX[i] < -90) {
                    cloudX[i] = WIDTH + 20;
                }
            }

            int birdWidth = BIRD_SPRITE[0].length * PIXEL_SIZE;
            int birdHeight = BIRD_SPRITE.length * PIXEL_SIZE;
            Rectangle birdHitbox = new Rectangle(birdX + 4, birdY + 4, birdWidth - 8, birdHeight - 6);

            if (birdY < 0 || birdY + birdHeight >= HEIGHT - GROUND_HEIGHT) {
                triggerGameOver();
                return;
            }

            for (int i = 0; i < PIPE_COUNT; i++) {
                pipeX[i] -= pipeSpeed;

                // Score, Sound Effect, at Progressive Speed-Up
                if (!pipePassed[i] && pipeX[i] + PIPE_WIDTH < birdX) {
                    pipePassed[i] = true;
                    score++;
                    scoreLabel.setText("SCORE: " + score);
                    playPointSound();

                    // Bibilis ng +1 every 5 points (max speed: 10)
                    pipeSpeed = Math.min(10, basePipeSpeed + (score / 5));

                    if (score > highScore) {
                        highScore = score;
                        highScoreLabel.setText("BEST: " + highScore);
                    }
                }

                // Recycle pipe gamit ang while loop
                if (pipeX[i] + PIPE_WIDTH < 0) {
                    int farthestX = 0;
                    int j = 0;
                    while (j < PIPE_COUNT) {
                        if (pipeX[j] > farthestX) {
                            farthestX = pipeX[j];
                        }
                        j++;
                    }
                    pipeX[i] = farthestX + PIPE_SPACING;
                    pipeGapY[i] = 80 + rand.nextInt(HEIGHT - GROUND_HEIGHT - pipeGap - 140);
                    pipePassed[i] = false;
                }

                Rectangle topPipe = new Rectangle(pipeX[i], 0, PIPE_WIDTH, pipeGapY[i]);
                Rectangle bottomPipe = new Rectangle(pipeX[i], pipeGapY[i] + pipeGap, PIPE_WIDTH,
                        HEIGHT - GROUND_HEIGHT - (pipeGapY[i] + pipeGap));

                if (birdHitbox.intersects(topPipe) || birdHitbox.intersects(bottomPipe)) {
                    triggerGameOver();
                    return;
                }
            }

            repaint();
        }

        private void triggerGameOver() {
            gameOver = true;
            stopGame();
            repaint();

            String message = "Game Over!\n\nScore: " + score + "\nBest Score: " + highScore;
            String[] options = {"Play Again", "Main Menu"};
            int choice = JOptionPane.showOptionDialog(
                this,
                message,
                "Flappy Bird",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0) {
                startNewGame(currentDifficulty);
            } else {
                cardLayout.show(mainContainer, "MENU");
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 1. Sunset Gradient Sky
            GradientPaint skyGradient = new GradientPaint(
                0, 0, new Color(55, 35, 95),
                0, HEIGHT - GROUND_HEIGHT, new Color(255, 130, 100)
            );
            g2.setPaint(skyGradient);
            g2.fillRect(0, 0, WIDTH, HEIGHT - GROUND_HEIGHT);

            // 2. Setting Sun
            g2.setColor(new Color(255, 210, 110, 180));
            g2.fillOval(340, 290, 90, 90);

            // 3. Moving Clouds
            g2.setColor(new Color(255, 255, 255, 130));
            for (int i = 0; i < cloudX.length; i++) {
                g2.fillOval(cloudX[i], cloudY[i], 65, 28);
                g2.fillOval(cloudX[i] + 15, cloudY[i] - 12, 40, 30);
            }

            // 4. Distant City Skyline Silhouette
            g2.setColor(new Color(45, 28, 65, 160));
            int[] buildingHeights = {70, 110, 55, 130, 85, 95, 60, 120, 75, 100};
            for (int i = 0; i < buildingHeights.length; i++) {
                int bx = i * 50;
                int bh = buildingHeights[i];
                g2.fillRect(bx, HEIGHT - GROUND_HEIGHT - bh, 48, bh);
            }

            // 5. Sleek Metallic/Teal Pipes with Highlight
            for (int i = 0; i < PIPE_COUNT; i++) {
                drawPipe(g2, pipeX[i], 0, PIPE_WIDTH, pipeGapY[i], true);

                int bottomY = pipeGapY[i] + pipeGap;
                int bottomH = HEIGHT - GROUND_HEIGHT - bottomY;
                drawPipe(g2, pipeX[i], bottomY, PIPE_WIDTH, bottomH, false);
            }

            // 6. Ground (Dark Slate + Coral Top Strip)
            g2.setColor(new Color(38, 28, 56));
            g2.fillRect(0, HEIGHT - GROUND_HEIGHT, WIDTH, GROUND_HEIGHT);
            g2.setColor(ACCENT_CORAL);
            g2.fillRect(0, HEIGHT - GROUND_HEIGHT, WIDTH, 10);

            // 7. Draw 2D Array Bird Sprite
            for (int r = 0; r < BIRD_SPRITE.length; r++) {
                for (int c = 0; c < BIRD_SPRITE[r].length; c++) {
                    int colorId = BIRD_SPRITE[r][c];
                    if (colorId != 0) {
                        g2.setColor(BIRD_COLORS[colorId]);
                        g2.fillRect(birdX + (c * PIXEL_SIZE), birdY + (r * PIXEL_SIZE), PIXEL_SIZE, PIXEL_SIZE);
                    }
                }
            }
        }

        private void drawPipe(Graphics2D g2, int x, int y, int w, int h, boolean isTop) {
            g2.setColor(new Color(45, 160, 145));
            g2.fillRect(x, y, w, h);

            g2.setColor(new Color(95, 210, 190));
            g2.fillRect(x + 6, y, 10, h);

            g2.setColor(new Color(25, 90, 85));
            g2.drawRect(x, y, w, h);

            int capY = isTop ? (y + h - 20) : y;
            g2.setColor(new Color(45, 160, 145));
            g2.fillRect(x - 4, capY, w + 8, 20);
            g2.setColor(new Color(25, 90, 85));
            g2.drawRect(x - 4, capY, w + 8, 20);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FlappyBird());
    }
}