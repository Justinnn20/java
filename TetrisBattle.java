import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class TetrisBattle extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;

    private GamePanel gamePanel;
    private JLabel statusLabel;
    private JLabel timerLabel;
    private JLabel p1ScoreLabel, p2ScoreLabel;
    private String currentMode = "1P vs Bot (Easy)";

    // Theme Colors
    private final Color BG_DARK = new Color(18, 18, 28);
    private final Color PANEL_DARK = new Color(28, 28, 42);
    private final Color ACCENT_CYAN = new Color(0, 220, 255);
    private final Color ACCENT_ORANGE = new Color(255, 165, 0);

    public TetrisBattle() {
        setTitle("Tetris Battle - Final Lab Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        JPanel menuScreen = createMenuScreen();
        JPanel gameScreen = createGameScreen();

        mainContainer.add(menuScreen, "MENU");
        mainContainer.add(gameScreen, "GAME");

        add(mainContainer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ==========================================
    // INTRO / MAIN MENU SCREEN
    // ==========================================
    private JPanel createMenuScreen() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(BG_DARK);
        menu.setBorder(new EmptyBorder(50, 90, 50, 90));

        JLabel titleLabel = new JLabel("TETRIS BATTLE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(ACCENT_CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("2-Minute KO Match — Select Game Mode");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(Box.createVerticalGlue());
        menu.add(titleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 10)));
        menu.add(subtitleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 35)));

        String[] modes = {
            "1P vs Bot (Easy)",
            "1P vs Bot (Medium)",
            "1P vs Bot (Hard)",
            "2P Local"
        };
        Color[] btnColors = {
            new Color(46, 204, 113),   // Green
            new Color(243, 156, 18),   // Yellow-Orange
            new Color(231, 76, 60),    // Red
            new Color(52, 152, 219)    // Blue
        };

        for (int i = 0; i < modes.length; i++) {
            String modeName = modes[i];
            JButton btn = createStyledButton(modeName, btnColors[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.addActionListener(e -> launchGame(modeName));
            menu.add(btn);
            menu.add(Box.createRigidArea(new Dimension(0, 12)));
        }

        menu.add(Box.createVerticalGlue());

        JLabel controlsInfo = new JLabel("P1: W A S D + Space   |   P2: Arrow Keys + Enter");
        controlsInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        controlsInfo.setForeground(new Color(150, 150, 170));
        controlsInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(controlsInfo);

        return menu;
    }

    // ==========================================
    // GAME SCREEN (TOP HUD + BOARDS + BOTTOM)
    // ==========================================
    private JPanel createGameScreen() {
        JPanel screen = new JPanel(new BorderLayout(0, 0));
        screen.setBackground(BG_DARK);

        JPanel topHud = new JPanel(new BorderLayout(10, 10));
        topHud.setBackground(PANEL_DARK);
        topHud.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(50, 50, 75)),
            new EmptyBorder(12, 20, 12, 20)
        ));

        p1ScoreLabel = new JLabel("P1: 0 | KO: 0");
        p1ScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p1ScoreLabel.setForeground(ACCENT_CYAN);

        JPanel centerHud = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        centerHud.setOpaque(false);

        timerLabel = new JLabel("02:00");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        timerLabel.setForeground(Color.WHITE);

        statusLabel = new JLabel("FIGHT!");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        statusLabel.setForeground(Color.YELLOW);

        JButton restartBtn = createSmallButton("Restart", new Color(70, 70, 95));
        restartBtn.addActionListener(e -> gamePanel.startNewGame(currentMode));

        JButton menuBtn = createSmallButton("Menu", new Color(180, 60, 60));
        menuBtn.addActionListener(e -> {
            gamePanel.stopGame();
            cardLayout.show(mainContainer, "MENU");
        });

        centerHud.add(restartBtn);
        centerHud.add(timerLabel);
        centerHud.add(statusLabel);
        centerHud.add(menuBtn);

        p2ScoreLabel = new JLabel("BOT: 0 | KO: 0");
        p2ScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p2ScoreLabel.setForeground(ACCENT_ORANGE);
        p2ScoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topHud.add(p1ScoreLabel, BorderLayout.WEST);
        topHud.add(centerHud, BorderLayout.CENTER);
        topHud.add(p2ScoreLabel, BorderLayout.EAST);

        gamePanel = new GamePanel();

        JPanel bottomBar = new JPanel(new GridLayout(1, 2));
        bottomBar.setBackground(PANEL_DARK);
        bottomBar.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel p1Ctrl = new JLabel("P1: [A/D] Move  [W] Rotate  [S] Soft Drop  [Space] Hard Drop");
        p1Ctrl.setForeground(Color.LIGHT_GRAY);
        p1Ctrl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel p2Ctrl = new JLabel("P2: [←/→] Move  [↑] Rotate  [↓] Soft Drop  [Enter] Hard Drop", SwingConstants.RIGHT);
        p2Ctrl.setForeground(Color.LIGHT_GRAY);
        p2Ctrl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        bottomBar.add(p1Ctrl);
        bottomBar.add(p2Ctrl);

        screen.add(topHud, BorderLayout.NORTH);
        screen.add(gamePanel, BorderLayout.CENTER);
        screen.add(bottomBar, BorderLayout.SOUTH);

        return screen;
    }

    private void launchGame(String mode) {
        currentMode = mode;
        cardLayout.show(mainContainer, "GAME");
        gamePanel.startNewGame(mode);
        statusLabel.setText("FIGHT!");
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, 45));
        btn.setPreferredSize(new Dimension(240, 45));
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
    // INNER CLASS: GAME PANEL (GUI & GAME LOOP)
    // ==========================================
    class GamePanel extends JPanel {
        private final int ROWS = 20;
        private final int COLS = 10;
        private final int CELL_SIZE = 25;

        private PlayerBoard p1, p2;
        private List<AttackProjectile> projectiles = new ArrayList<>();
        private Timer mainTimer;
        private Timer countdownTimer;
        private int timeLeftSeconds = 120; // 2 Minutes
        private int tickCount = 0;
        private boolean isTwoPlayer = false;
        private boolean isRunning = false;
        private int botDifficulty = 1; // 1 = Easy, 2 = Medium, 3 = Hard

        // 1D Array ng mga kulay
        private final Color[] COLORS = {
            new Color(22, 22, 34),      // 0: Empty Grid
            new Color(0, 240, 240),     // 1: Cyan (I)
            new Color(240, 240, 0),     // 2: Yellow (O)
            new Color(180, 0, 255),     // 3: Purple (T)
            new Color(255, 140, 0),     // 4: Orange (L)
            new Color(40, 100, 255),    // 5: Blue (J)
            new Color(40, 220, 80),     // 6: Green (S)
            new Color(255, 50, 70),     // 7: Red (Z)
            new Color(110, 110, 130)    // 8: Gray (Garbage)
        };

        // 3D Array ng Tetromino Shapes
        private final int[][][] SHAPES = {
            {{1, 1, 1, 1}},
            {{2, 2}, {2, 2}},
            {{0, 3, 0}, {3, 3, 3}},
            {{0, 0, 4}, {4, 4, 4}},
            {{5, 0, 0}, {5, 5, 5}},
            {{0, 6, 6}, {6, 6, 0}},
            {{7, 7, 0}, {0, 7, 7}}
        };

        public GamePanel() {
            setPreferredSize(new Dimension((COLS * CELL_SIZE * 2) + 250, ROWS * CELL_SIZE + 30));
            setBackground(BG_DARK);

            p1 = new PlayerBoard();
            p2 = new PlayerBoard();

            setupKeyBindings();
        }

        public void stopGame() {
            isRunning = false;
            if (mainTimer != null) mainTimer.stop();
            if (countdownTimer != null) countdownTimer.stop();
        }

        public void startNewGame(String mode) {
            stopGame();

            long sharedSeed = System.currentTimeMillis();
            p1.reset(sharedSeed);
            p2.reset(sharedSeed);
            projectiles.clear();
            tickCount = 0;
            timeLeftSeconds = 120;
            timerLabel.setText("02:00");
            timerLabel.setForeground(Color.WHITE);

            // MANDATORY STRUCTURE: switch statement
            switch (mode) {
                case "1P vs Bot (Easy)":
                    isTwoPlayer = false;
                    botDifficulty = 1;
                    break;
                case "1P vs Bot (Medium)":
                    isTwoPlayer = false;
                    botDifficulty = 2;
                    break;
                case "1P vs Bot (Hard)":
                    isTwoPlayer = false;
                    botDifficulty = 3;
                    break;
                case "2P Local":
                    isTwoPlayer = true;
                    break;
                default:
                    isTwoPlayer = false;
                    botDifficulty = 1;
                    break;
            }

            if (!isTwoPlayer) {
                p2.computeBestMove();
            }

            updateHudLabels();
            statusLabel.setText("FIGHT!");
            isRunning = true;

            countdownTimer = new Timer(1000, e -> {
                if (!isRunning) return;
                timeLeftSeconds--;
                int mins = timeLeftSeconds / 60;
                int secs = timeLeftSeconds % 60;
                timerLabel.setText(String.format("%02d:%02d", mins, secs));

                if (timeLeftSeconds <= 15) {
                    timerLabel.setForeground(Color.RED);
                }

                if (timeLeftSeconds <= 0) {
                    determineTimeUpWinner();
                }
            });
            countdownTimer.start();

            mainTimer = new Timer(60, e -> {
                if (!isRunning) return;
                tickCount++;

                if (p1.hitFlashTicks > 0) p1.hitFlashTicks--;
                if (p2.hitFlashTicks > 0) p2.hitFlashTicks--;

                handleAnimation(p1, p2, false, true);
                handleAnimation(p2, p1, !isTwoPlayer, false);
                updateProjectiles();

                if (!isTwoPlayer && tickCount % 4 == 0 && p2.clearAnimTicks == 0) {
                    runBotAI();
                }

                if (tickCount % 8 == 0) {
                    if (p1.clearAnimTicks == 0) updateBoard(p1, p2, false);
                    if (p2.clearAnimTicks == 0) updateBoard(p2, p1, !isTwoPlayer);
                    checkKnockouts();
                }

                repaint();
            });
            mainTimer.start();
            repaint();
        }

        private void updateHudLabels() {
            p1ScoreLabel.setText("P1: " + p1.score + " | KO: " + p1.koCount);
            p2ScoreLabel.setText((isTwoPlayer ? "P2: " : "BOT: ") + p2.score + " | KO: " + p2.koCount);
        }

        private void handleAnimation(PlayerBoard current, PlayerBoard opponent, boolean isBot, boolean isP1) {
            if (current.clearAnimTicks > 0) {
                current.clearAnimTicks--;
                if (current.clearAnimTicks == 0) {
                    int cleared = current.finishClearLines();
                    int garbageToSend = 0;

                    if (cleared == 1) {
                        current.score += 100;
                    } else if (cleared == 2) {
                        current.score += 300;
                        garbageToSend = 1;
                    } else if (cleared == 3) {
                        current.score += 500;
                        garbageToSend = 2;
                    } else if (cleared >= 4) {
                        current.score += 800;
                        garbageToSend = 3;
                    }

                    // Spawn Attack Projectile papunta sa kalaban
                    if (garbageToSend > 0) {
                        int p1CenterX = 25 + (COLS * CELL_SIZE) / 2;
                        int p2CenterX = 25 + (COLS * CELL_SIZE) + 135 + (COLS * CELL_SIZE) / 2;
                        int centerY = 15 + (ROWS * CELL_SIZE) / 2;

                        int startX = isP1 ? p1CenterX : p2CenterX;
                        int targetX = isP1 ? p2CenterX : p1CenterX;
                        Color orbColor = isP1 ? ACCENT_CYAN : ACCENT_ORANGE;

                        projectiles.add(new AttackProjectile(startX, centerY, targetX, centerY, garbageToSend, opponent, orbColor));
                    }

                    updateHudLabels();
                    current.spawnPiece();
                    if (isBot) {
                        current.computeBestMove();
                    }
                }
            }
        }

        private void updateProjectiles() {
            Iterator<AttackProjectile> it = projectiles.iterator();
            while (it.hasNext()) {
                AttackProjectile proj = it.next();
                proj.progress += 0.12;
                if (proj.progress >= 1.0) {
                    proj.targetBoard.addGarbageLine(proj.garbageLines);
                    proj.targetBoard.hitFlashTicks = 6; // Red flash impact
                    it.remove();
                }
            }
        }

        private void runBotAI() {
            Random rand = new Random();
            if (botDifficulty == 1) {
                int action = rand.nextInt(4);
                if (action == 0) p2.moveLeft();
                else if (action == 1) p2.moveRight();
                else if (action == 2) p2.rotate();
                else if (action == 3) {
                    updateBoard(p2, p1, true);
                    checkKnockouts();
                }
            } else {
                if (botDifficulty == 2 && rand.nextInt(100) < 25) {
                    int action = rand.nextInt(3);
                    if (action == 0) p2.moveLeft();
                    else if (action == 1) p2.moveRight();
                    return;
                }

                if (p2.currentRotation != p2.targetRotation) {
                    p2.rotate();
                } else if (p2.pieceCol < p2.targetCol) {
                    p2.moveRight();
                } else if (p2.pieceCol > p2.targetCol) {
                    p2.moveLeft();
                } else {
                    if (botDifficulty == 3) {
                        p2.pieceRow = p2.getGhostRow();
                        updateBoard(p2, p1, true);
                        checkKnockouts();
                    } else {
                        updateBoard(p2, p1, true);
                        checkKnockouts();
                    }
                }
            }
        }

        private void updateBoard(PlayerBoard current, PlayerBoard opponent, boolean isBot) {
            if (current.clearAnimTicks > 0) return;

            if (!current.moveDown()) {
                current.lockPiece();
                current.score += 10;
                updateHudLabels();

                if (current.checkFullRows()) {
                    current.clearAnimTicks = 5;
                } else {
                    current.spawnPiece();
                    if (isBot && !current.toppedOut) {
                        current.computeBestMove();
                    }
                }
            }
        }

        private void checkKnockouts() {
            if (p1.toppedOut) {
                p2.koCount++;
                p1.clearBoardForKO();
                statusLabel.setText(isTwoPlayer ? "P2 KO!" : "BOT KO!");
                updateHudLabels();
            }
            if (p2.toppedOut) {
                p1.koCount++;
                p2.clearBoardForKO();
                if (!isTwoPlayer) p2.computeBestMove();
                statusLabel.setText("P1 KO!");
                updateHudLabels();
            }
        }

        private void determineTimeUpWinner() {
            String p2Name = isTwoPlayer ? "P2" : "BOT";
            if (p1.koCount > p2.koCount) {
                endGame("P1 WINS! (" + p1.koCount + " KO)");
            } else if (p2.koCount > p1.koCount) {
                endGame(p2Name + " WINS! (" + p2.koCount + " KO)");
            } else {
                if (p1.score > p2.score) {
                    endGame("P1 WINS BY SCORE!");
                } else if (p2.score > p1.score) {
                    endGame(p2Name + " WINS BY SCORE!");
                } else {
                    endGame("DRAW!");
                }
            }
        }

        private void endGame(String message) {
            stopGame();
            repaint();
            statusLabel.setText(message);

            String p2Name = isTwoPlayer ? "P2" : "BOT";
            String summary = "TIME'S UP!\n" + message + "\n\n"
                    + "P1 -> KO: " + p1.koCount + " | Score: " + p1.score + "\n"
                    + p2Name + " -> KO: " + p2.koCount + " | Score: " + p2.score;

            String[] options = {"Play Again", "Main Menu", "View Board"};
            int choice = JOptionPane.showOptionDialog(
                this,
                summary,
                "Match Over",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0) {
                startNewGame(currentMode);
            } else if (choice == 1) {
                cardLayout.show(mainContainer, "MENU");
            } else {
                statusLabel.setText(message + " (Viewing Board)");
                repaint();
            }
        }

        private void setupKeyBindings() {
            InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();

            // P1 Controls
            bindKey(im, am, "A", "p1Left", () -> { if (isRunning && p1.clearAnimTicks == 0) { p1.moveLeft(); repaint(); } });
            bindKey(im, am, "D", "p1Right", () -> { if (isRunning && p1.clearAnimTicks == 0) { p1.moveRight(); repaint(); } });
            bindKey(im, am, "W", "p1Rotate", () -> { if (isRunning && p1.clearAnimTicks == 0) { p1.rotate(); repaint(); } });
            bindKey(im, am, "S", "p1Down", () -> { if (isRunning && p1.clearAnimTicks == 0) { updateBoard(p1, p2, false); checkKnockouts(); repaint(); } });
            bindKey(im, am, "SPACE", "p1HardDrop", () -> {
                if (isRunning && p1.clearAnimTicks == 0) {
                    p1.pieceRow = p1.getGhostRow();
                    updateBoard(p1, p2, false);
                    checkKnockouts();
                    repaint();
                }
            });

            // P2 Controls
            bindKey(im, am, "LEFT", "p2Left", () -> { if (isRunning && isTwoPlayer && p2.clearAnimTicks == 0) { p2.moveLeft(); repaint(); } });
            bindKey(im, am, "RIGHT", "p2Right", () -> { if (isRunning && isTwoPlayer && p2.clearAnimTicks == 0) { p2.moveRight(); repaint(); } });
            bindKey(im, am, "UP", "p2Rotate", () -> { if (isRunning && isTwoPlayer && p2.clearAnimTicks == 0) { p2.rotate(); repaint(); } });
            bindKey(im, am, "DOWN", "p2Down", () -> { if (isRunning && isTwoPlayer && p2.clearAnimTicks == 0) { updateBoard(p2, p1, false); checkKnockouts(); repaint(); } });
            bindKey(im, am, "ENTER", "p2HardDrop", () -> {
                if (isRunning && isTwoPlayer && p2.clearAnimTicks == 0) {
                    p2.pieceRow = p2.getGhostRow();
                    updateBoard(p2, p1, false);
                    checkKnockouts();
                    repaint();
                }
            });
        }

        private void bindKey(InputMap im, ActionMap am, String key, String name, Runnable action) {
            im.put(KeyStroke.getKeyStroke(key), name);
            am.put(name, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) { action.run(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            drawBoard(g2, p1, 25, 15, ACCENT_CYAN);
            drawNextBox(g2, p1, 25 + (COLS * CELL_SIZE) + 15, 15, ACCENT_CYAN, "P1 NEXT");

            int p2X = 25 + (COLS * CELL_SIZE) + 135;
            drawBoard(g2, p2, p2X, 15, ACCENT_ORANGE);
            drawNextBox(g2, p2, p2X + (COLS * CELL_SIZE) + 15, 15, ACCENT_ORANGE, isTwoPlayer ? "P2 NEXT" : "BOT NEXT");

            // Draw Flying Attack Projectiles
            for (AttackProjectile proj : projectiles) {
                int currX = (int) (proj.startX + (proj.targetX - proj.startX) * proj.progress);
                int arcOffset = (int) (Math.sin(proj.progress * Math.PI) * -50);
                int currY = (int) (proj.startY + (proj.targetY - proj.startY) * proj.progress) + arcOffset;

                // Outer Glow
                g2.setColor(new Color(proj.color.getRed(), proj.color.getGreen(), proj.color.getBlue(), 100));
                g2.fillOval(currX - 18, currY - 18, 36, 36);

                // Inner Core
                g2.setColor(proj.color);
                g2.fillOval(currX - 11, currY - 11, 22, 22);

                // Attack Value Text
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString("+" + proj.garbageLines, currX - 7, currY + 4);
            }
        }

        private void drawNextBox(Graphics2D g, PlayerBoard board, int x, int y, Color borderColor, String title) {
            g.setColor(PANEL_DARK);
            g.fillRect(x, y, 95, 95);
            g.setColor(borderColor);
            g.drawRect(x, y, 95, 95);

            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.drawString(title, x + 10, y + 18);

            if (board.nextPiece != null) {
                int miniSize = 18;
                int startX = x + (95 - board.nextPiece[0].length * miniSize) / 2;
                int startY = y + 25 + (65 - board.nextPiece.length * miniSize) / 2;

                for (int r = 0; r < board.nextPiece.length; r++) {
                    for (int c = 0; c < board.nextPiece[r].length; c++) {
                        int val = board.nextPiece[r][c];
                        if (val != 0) {
                            g.setColor(COLORS[val]);
                            g.fillRect(startX + c * miniSize, startY + r * miniSize, miniSize - 1, miniSize - 1);
                        }
                    }
                }
            }
        }

        private void drawBoard(Graphics2D g, PlayerBoard board, int offsetX, int offsetY, Color borderColor) {
            if (board.hitFlashTicks > 0) {
                g.setColor(board.hitFlashTicks % 2 == 0 ? Color.RED : Color.WHITE);
                g.setStroke(new BasicStroke(3));
            } else {
                g.setColor(borderColor);
                g.setStroke(new BasicStroke(1));
            }
            g.drawRect(offsetX - 2, offsetY - 2, COLS * CELL_SIZE + 3, ROWS * CELL_SIZE + 3);
            g.setStroke(new BasicStroke(1));

            for (int r = 0; r < ROWS; r++) {
                boolean isFlashing = board.clearAnimTicks > 0 && board.clearingRows.contains(r);
                for (int c = 0; c < COLS; c++) {
                    if (isFlashing) {
                        g.setColor(board.clearAnimTicks % 2 == 0 ? Color.WHITE : Color.YELLOW);
                        g.fillRect(offsetX + c * CELL_SIZE, offsetY + r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    } else {
                        drawBlock(g, offsetX + c * CELL_SIZE, offsetY + r * CELL_SIZE, board.grid[r][c]);
                    }
                }
            }

            if (board.currentPiece != null && board.clearAnimTicks == 0) {
                int ghostRow = board.getGhostRow();
                g.setColor(new Color(255, 255, 255, 60));
                for (int r = 0; r < board.currentPiece.length; r++) {
                    for (int c = 0; c < board.currentPiece[r].length; c++) {
                        if (board.currentPiece[r][c] != 0) {
                            g.drawRect(offsetX + (board.pieceCol + c) * CELL_SIZE + 2,
                                       offsetY + (ghostRow + r) * CELL_SIZE + 2, CELL_SIZE - 4, CELL_SIZE - 4);
                        }
                    }
                }

                for (int r = 0; r < board.currentPiece.length; r++) {
                    for (int c = 0; c < board.currentPiece[r].length; c++) {
                        int val = board.currentPiece[r][c];
                        if (val != 0) {
                            drawBlock(g, offsetX + (board.pieceCol + c) * CELL_SIZE,
                                         offsetY + (board.pieceRow + r) * CELL_SIZE, val);
                        }
                    }
                }
            }
        }

        private void drawBlock(Graphics2D g, int x, int y, int colorId) {
            if (colorId == 0) {
                g.setColor(COLORS[0]);
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(new Color(35, 35, 52));
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
            } else {
                Color base = COLORS[colorId];
                g.setColor(base);
                g.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);
                g.setColor(base.brighter());
                g.drawRect(x + 2, y + 2, CELL_SIZE - 5, CELL_SIZE - 5);
            }
        }

        // ==========================================
        // INNER CLASS: ATTACK PROJECTILE ANIMATION
        // ==========================================
        class AttackProjectile {
            int startX, startY, targetX, targetY;
            double progress = 0.0;
            int garbageLines;
            PlayerBoard targetBoard;
            Color color;

            public AttackProjectile(int startX, int startY, int targetX, int targetY, int garbageLines, PlayerBoard targetBoard, Color color) {
                this.startX = startX;
                this.startY = startY;
                this.targetX = targetX;
                this.targetY = targetY;
                this.garbageLines = garbageLines;
                this.targetBoard = targetBoard;
                this.color = color;
            }
        }

        // ==========================================
        // INNER CLASS: PLAYER BOARD LOGIC
        // ==========================================
        class PlayerBoard {
            int[][] grid = new int[ROWS][COLS];
            int[][] currentPiece;
            int[][] nextPiece;
            int pieceRow, pieceCol;
            int currentRotation = 0;
            int targetRotation = 0;
            int targetCol = 0;
            int score = 0;
            int koCount = 0;
            boolean toppedOut = false;
            int clearAnimTicks = 0;
            int hitFlashTicks = 0;
            List<Integer> clearingRows = new ArrayList<>();
            Random pieceRand;
            Random garbageRand = new Random();

            public void reset(long seed) {
                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        grid[r][c] = 0;
                    }
                }
                score = 0;
                koCount = 0;
                toppedOut = false;
                clearAnimTicks = 0;
                hitFlashTicks = 0;
                clearingRows.clear();
                pieceRand = new Random(seed);
                nextPiece = SHAPES[pieceRand.nextInt(SHAPES.length)];
                spawnPiece();
            }

            public void clearBoardForKO() {
                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        grid[r][c] = 0;
                    }
                }
                toppedOut = false;
                clearAnimTicks = 0;
                hitFlashTicks = 0;
                clearingRows.clear();
                spawnPiece();
            }

            public void spawnPiece() {
                currentPiece = nextPiece;
                nextPiece = SHAPES[pieceRand.nextInt(SHAPES.length)];
                pieceRow = 0;
                pieceCol = (COLS / 2) - (currentPiece[0].length / 2);
                currentRotation = 0;

                if (!isValidMove(currentPiece, pieceRow, pieceCol)) {
                    toppedOut = true;
                }
            }

            public int getGhostRow() {
                int r = pieceRow;
                while (isValidMove(currentPiece, r + 1, pieceCol)) {
                    r++;
                }
                return r;
            }

            public boolean moveDown() {
                if (isValidMove(currentPiece, pieceRow + 1, pieceCol)) {
                    pieceRow++;
                    return true;
                }
                return false;
            }

            public void moveLeft() {
                if (isValidMove(currentPiece, pieceRow, pieceCol - 1)) pieceCol--;
            }

            public void moveRight() {
                if (isValidMove(currentPiece, pieceRow, pieceCol + 1)) pieceCol++;
            }

            public void rotate() {
                int[][] rotated = rotateMatrix(currentPiece);
                if (isValidMove(rotated, pieceRow, pieceCol)) {
                    currentPiece = rotated;
                    currentRotation = (currentRotation + 1) % 4;
                }
            }

            private int[][] rotateMatrix(int[][] mat) {
                int rows = mat.length;
                int cols = mat[0].length;
                int[][] rotated = new int[cols][rows];
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        rotated[c][rows - 1 - r] = mat[r][c];
                    }
                }
                return rotated;
            }

            public void computeBestMove() {
                int bestScore = Integer.MIN_VALUE;
                targetRotation = 0;
                targetCol = pieceCol;

                int[][] testPiece = currentPiece;
                for (int rot = 0; rot < 4; rot++) {
                    for (int col = 0; col <= COLS - testPiece[0].length; col++) {
                        if (!isValidMove(testPiece, pieceRow, col)) continue;

                        int testRow = pieceRow;
                        while (isValidMove(testPiece, testRow + 1, col)) {
                            testRow++;
                        }

                        int eval = evaluateBoard(testPiece, testRow, col);
                        if (eval > bestScore) {
                            bestScore = eval;
                            targetRotation = rot;
                            targetCol = col;
                        }
                    }
                    testPiece = rotateMatrix(testPiece);
                }
            }

            private int evaluateBoard(int[][] piece, int row, int col) {
                int[][] temp = new int[ROWS][COLS];
                for (int r = 0; r < ROWS; r++) {
                    System.arraycopy(grid[r], 0, temp[r], 0, COLS);
                }

                for (int r = 0; r < piece.length; r++) {
                    for (int c = 0; c < piece[r].length; c++) {
                        if (piece[r][c] != 0) {
                            temp[row + r][col + c] = piece[r][c];
                        }
                    }
                }

                int lines = 0;
                for (int r = 0; r < ROWS; r++) {
                    boolean full = true;
                    for (int c = 0; c < COLS; c++) {
                        if (temp[r][c] == 0) { full = false; break; }
                    }
                    if (full) lines++;
                }

                int holes = 0;
                int[] heights = new int[COLS];
                for (int c = 0; c < COLS; c++) {
                    boolean blockFound = false;
                    for (int r = 0; r < ROWS; r++) {
                        if (temp[r][c] != 0) {
                            if (!blockFound) {
                                heights[c] = ROWS - r;
                                blockFound = true;
                            }
                        } else if (blockFound) {
                            holes++;
                        }
                    }
                }

                int bumpiness = 0;
                int totalHeight = 0;
                for (int c = 0; c < COLS; c++) {
                    totalHeight += heights[c];
                    if (c < COLS - 1) {
                        bumpiness += Math.abs(heights[c] - heights[c + 1]);
                    }
                }

                return (lines * 150) - (holes * 50) - (totalHeight * 4) - (bumpiness * 3);
            }

            private boolean isValidMove(int[][] piece, int newRow, int newCol) {
                for (int r = 0; r < piece.length; r++) {
                    for (int c = 0; c < piece[r].length; c++) {
                        if (piece[r][c] != 0) {
                            int targetR = newRow + r;
                            int targetC = newCol + c;
                            if (targetR < 0 || targetR >= ROWS || targetC < 0 || targetC >= COLS) return false;
                            if (grid[targetR][targetC] != 0) return false;
                        }
                    }
                }
                return true;
            }

            public void lockPiece() {
                for (int r = 0; r < currentPiece.length; r++) {
                    for (int c = 0; c < currentPiece[r].length; c++) {
                        if (currentPiece[r][c] != 0) {
                            grid[pieceRow + r][pieceCol + c] = currentPiece[r][c];
                        }
                    }
                }
            }

            public boolean checkFullRows() {
                clearingRows.clear();
                for (int r = ROWS - 1; r >= 0; r--) {
                    boolean full = true;
                    for (int c = 0; c < COLS; c++) {
                        if (grid[r][c] == 0) {
                            full = false;
                            break;
                        }
                    }
                    if (full) {
                        clearingRows.add(r);
                    }
                }
                return !clearingRows.isEmpty();
            }

            public int finishClearLines() {
                int count = clearingRows.size();
                for (int r = ROWS - 1; r >= 0; r--) {
                    boolean full = true;
                    for (int c = 0; c < COLS; c++) {
                        if (grid[r][c] == 0) {
                            full = false;
                            break;
                        }
                    }
                    if (full) {
                        for (int shiftR = r; shiftR > 0; shiftR--) {
                            System.arraycopy(grid[shiftR - 1], 0, grid[shiftR], 0, COLS);
                        }
                        grid[0] = new int[COLS];
                        r++;
                    }
                }
                clearingRows.clear();
                return count;
            }

            public void addGarbageLine(int count) {
                for (int i = 0; i < count; i++) {
                    for (int r = 0; r < ROWS - 1; r++) {
                        System.arraycopy(grid[r + 1], 0, grid[r], 0, COLS);
                    }
                    int hole = garbageRand.nextInt(COLS);
                    for (int c = 0; c < COLS; c++) {
                        grid[ROWS - 1][c] = (c == hole) ? 0 : 8;
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TetrisBattle());
    }
}