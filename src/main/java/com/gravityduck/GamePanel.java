package com.gravityduck;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements Runnable {
    private Thread gameThread;
    private boolean running = false;
    private Utils.GameState gameState = Utils.GameState.MENU;

    private int level = 1;
    private BufferedImage backGroundMenu;
    private BufferedImage mainMenu;
    private BufferedImage backGroundInGame;

    private GameMap gameMap;
    private Player player;
    private SwitchButton switchButton;
    private EnemyManager enemyManager;
    private AudioPlayer audio;

    private int bgX = 0;
    private float alphaFade = 0.0f;
    private boolean fadeOut = false;
    private boolean isCheated = false;

    public GamePanel() {
        setPreferredSize(new Dimension(Utils.WIDTH, Utils.HEIGHT));
        setFocusable(true);
        requestFocusInWindow();

        audio = new AudioPlayer();
        player = new Player(audio);
        switchButton = new SwitchButton(audio);
        gameMap = new GameMap();
        enemyManager = new EnemyManager();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameState == Utils.GameState.MENU) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        fadeOut = true;
                        gameState = Utils.GameState.TRANSITION_OUT;
                    }
                } else if (gameState == Utils.GameState.PLAYING) {
                    if (e.getKeyCode() == KeyEvent.VK_D && e.isControlDown()) { // Using Ctrl+D for cheat just in case
                        isCheated = true;
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        player.reset();
                        gameMap.reset();
                        fadeOut = true;
                        gameState = Utils.GameState.TRANSITION_OUT;
                    } else {
                        player.handleKeyPressed(e);
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (gameState == Utils.GameState.PLAYING) {
                    player.handleKeyReleased(e);
                }
            }
        });

        initGame();
    }

    private void initGame() {
        gameMap.loadTiles();
        gameMap.loadPlayerAnimation(player, switchButton);
        gameMap.loadEggAnimation();
        enemyManager.loadTextures();

        backGroundMenu = TextureLoader.loadImage("GravityDuckJava/res/image/Menu/BG.png");
        mainMenu = TextureLoader.loadImage("GravityDuckJava/res/image/Menu/Main.png");
        backGroundInGame = TextureLoader.loadImage("GravityDuckJava/res/image/Game/BG.png");

        audio.playAllTime("bgr");
    }

    public void startGameThread() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            running = true;
            gameThread.start();
        }
    }

    @Override
    public void run() {
        long targetTime = 1000000000L / Utils.TARGET_FPS;
        long lastTime = System.nanoTime();

        while (running) {
            long now = System.nanoTime();
            long updateLength = now - lastTime;

            if (updateLength >= targetTime) {
                lastTime += targetTime;
                
                // Prevent spiral of death if running too slow
                if (System.nanoTime() - lastTime > targetTime) {
                    lastTime = System.nanoTime();
                }
                
                update();
                repaint();
            } else {
                long sleepTime = (targetTime - updateLength) / 1000000L;
                if (sleepTime > 1) {
                    try {
                        Thread.sleep(sleepTime - 1); // Sleep a bit less to avoid oversleeping
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void update() {
        if (gameState == Utils.GameState.MENU) {
            bgX -= 1;
            if (bgX <= -Utils.WIDTH) {
                bgX = 0;
            }
        } else if (gameState == Utils.GameState.TRANSITION_OUT) {
            alphaFade += 0.05f;
            if (alphaFade >= 1.0f) {
                alphaFade = 1.0f;
                if (level == 1 && player.checkLive()) { // Transitioning to PLAYING
                    gameState = Utils.GameState.PLAYING;
                } else if (!player.checkLive()) { // Player died
                    player.reset();
                    gameState = Utils.GameState.PLAYING;
                } else {
                    gameState = Utils.GameState.PLAYING; // For next level or menu back to game
                }
                fadeOut = false;
            }
        } else if (gameState == Utils.GameState.PLAYING && !fadeOut) {
            if (alphaFade > 0) {
                alphaFade -= 0.05f;
                if (alphaFade < 0) alphaFade = 0;
            }

            if (isCheated) {
                player.setPicked(true);
                isCheated = false;
            }

            // Load map if not already loaded (simplified here, assuming map resets handle re-loads)
            // Need to make sure map only loads once per level
            if (Utils.isSpawning && player.checkLive()) {
                gameMap.loadMap(level, player, switchButton, enemyManager);
            }

            if (player.checkPicked()) {
                gameMap.update(player);
                Utils.isSpawning = true;
                if (player.checkPickedSuccess()) {
                    level++;
                    level = Math.min(level, 15);
                    player.reset();
                    gameMap.reset();
                    fadeOut = true;
                    gameState = Utils.GameState.TRANSITION_OUT;
                }
            } else {
                gameMap.update(player);
            }

            if (Utils.isSpawning && !player.checkPicked()) {
                player.update();
            } else if (Utils.isSpawning && player.checkPicked()) {
                player.update();
            } else {
                player.doPlayer();
                switchButton.checkCollision(player);
                enemyManager.update(player);
            }

            if (!player.checkLive()) {
                Utils.isSpawning = true;
                fadeOut = true;
                gameState = Utils.GameState.TRANSITION_OUT;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        if (gameState == Utils.GameState.MENU || (gameState == Utils.GameState.TRANSITION_OUT && level == 1 && player.checkLive())) {
            if (backGroundMenu != null) {
                g2d.drawImage(backGroundMenu, bgX, 0, Utils.WIDTH, Utils.HEIGHT, null);
                g2d.drawImage(backGroundMenu, bgX + Utils.WIDTH, 0, Utils.WIDTH, Utils.HEIGHT, null);
            }
            if (mainMenu != null) {
                g2d.drawImage(mainMenu, 0, 0, Utils.WIDTH, Utils.HEIGHT, null);
            }
        } else if (gameState == Utils.GameState.PLAYING || gameState == Utils.GameState.TRANSITION_OUT) {
            if (backGroundInGame != null) {
                g2d.drawImage(backGroundInGame, 0, 0, Utils.WIDTH, Utils.HEIGHT, null);
            }

            gameMap.drawMap(g2d);
            
            if (player.checkPicked()) {
                gameMap.pickEgg(g2d, player);
                if (Utils.isSpawning) {
                    player.hidePlayer(g2d);
                }
            } else {
                gameMap.spawnEgg(g2d, player, 1);
                if (Utils.isSpawning) {
                    player.loadPlayer(g2d);
                } else {
                    player.showPlayer(g2d);
                }
            }
            
            switchButton.spawn(g2d);
            enemyManager.render(g2d);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            g2d.drawString("Level: " + (level < 10 ? "0" + level : level), 10, 20);

            if (player.checkPicked()) {
                g2d.setFont(new Font("Arial", Font.BOLD, 64));
                g2d.setColor(Color.YELLOW);
                FontMetrics fm = g2d.getFontMetrics();
                String pass = "Passed!";
                int textWidth = fm.stringWidth(pass);
                g2d.drawString(pass, (Utils.WIDTH - textWidth) / 2, Utils.HEIGHT / 2);
            }
        }

        if (alphaFade > 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaFade));
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, Utils.WIDTH, Utils.HEIGHT);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
        
        Toolkit.getDefaultToolkit().sync();
    }
}
