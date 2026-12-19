package parkour;

import parkour.characters.Character;
import parkour.characters.CharacterFactory;
import parkour.characters.SpriteLoader;
import parkour.levels.Level;
import parkour.levels.LevelFactory;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParkourGame extends JPanel implements Runnable, KeyListener, MouseListener, MouseMotionListener {

    // --- GAME CONSTANTS ---
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final int LARGE_CHARACTER_SPRITE_WIDTH = 70;
    private static final int LARGE_CHARACTER_SPRITE_HEIGHT = 116;
    private static final int GRAVITY = 1;
    private static final int JUMP_STRENGTH = -17; 
    private static final int FPS = 60;
    
    // Skill Constants
    private static final int DASH_SPEED = 15;
    private static final int DASH_DURATION = 10;
    private static final int JETT_DASH_SPRITE_LINGER = 12;
    private static final int DASH_COOLDOWN_DURATION = 15 * FPS;
    private static final int GHOST_DURATION = 120; 
    private static final int JUMP_WIND_DURATION = 18;
    private static final int LANDING_SPRITE_DURATION = 8;
    private static final int JETT_LANDING_SPRITE_DURATION = 18;
    private static final int ROLL_ANIMATION_FRAME_DURATION = FPS * 150 / 1000;
    private static final BufferedImage WIND_SPRITE = SpriteLoader.load("wind.png");

    // --- GAME STATES ---
    private enum GameState { START_MENU, CHAR_SELECT, MAP_SELECT, PLAYING, GAME_OVER, WIN }
    private GameState currentState = GameState.START_MENU;
    private final StartMenuUI startMenuUI = new StartMenuUI();
    private final CharacterSelectionUI characterSelectionUI = new CharacterSelectionUI();
    private final LevelSelectionUI levelSelectionUI = new LevelSelectionUI();
    private final AudioSettingsUI audioSettingsUI = new AudioSettingsUI();
    private final GameAudio gameAudio = new GameAudio();
    private boolean audioSettingsOpen;
    private boolean audioPreviewErrorShown;

    // --- PLAYER VARIABLES ---
    private int playerX = 50, playerY = 400;
    private int playerWidth = 42, playerHeight = 70;
    private int velY = 0;
    private int velX = 0;
    private int facingDirection = 1;
    private boolean isAirborne = false;
    
    // --- CAMERA ---
    private double camX = 0;
    private double camY = 0;

    // --- CHARACTER SELECTION ---
    private Character selectedCharacter = CharacterFactory.create(1);

    // --- ABILITY STATES ---
    private boolean canDoubleJump = true; 
    private boolean isDashing = false;    
    private int dashTimer = 0;            
    private int jettDashSpriteTimer = 0;
    private boolean canDash = true;       
    private int dashCooldownTimer = 0;
    private boolean isGhostMode = false;  
    private int ghostTimer = 0;           
    private boolean canGhost = true;      
    private int jumpWindTimer = 0;
    private int landingAnimationTimer = 0;

    // --- MAP DATA ---
    private List<Rectangle> platforms = new ArrayList<Rectangle>();
    private List<Rectangle> enemies = new ArrayList<Rectangle>();
    private ArrayList<Rectangle> rainDrops = new ArrayList<>();
    private Rectangle goalRect;
    private Level currentLevel;
    private String mapName = "";
    private String deathMessage = "YOU DIED";
    private int currentMapId = 1;

    // --- UI BUTTONS ---
    private Rectangle changeCharBtn = new Rectangle(580, 10, 200, 30);
    private Rectangle retryBtn = new Rectangle(250, 300, 300, 50);
    private Rectangle menuBtn = new Rectangle(250, 370, 300, 50);

    // --- SYSTEM ---
    private Thread gameThread; 
    private Random visualRandom = new Random(); 
    private int rollAnimationTick = 0;
    private int rollAnimationFrame = 0;

    public ParkourGame() {
        this(-1);
    }

    public ParkourGame(int startingLevel) {
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        if (startingLevel > 0) {
            loadMap(startingLevel);
            currentState = GameState.PLAYING;
        }
    }

    // --- OPTIMIZED GAME LOOP (60 FPS) ---
    public void startGame() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    private void update() {
        updateRollAnimation();
        characterSelectionUI.updateAnimation(currentState == GameState.CHAR_SELECT);
        if (currentState == GameState.PLAYING && !audioSettingsOpen) {
            updatePhysics();
            updateRain(); 
            updateCamera();
            checkWinCondition();
            checkDeath();
            updateCooldowns();
        }
    }

    private void updateRollAnimation() {
        if (currentState == GameState.PLAYING && velX != 0 && velY == 0 && !isAirborne) {
            rollAnimationTick++;
            if (rollAnimationTick >= ROLL_ANIMATION_FRAME_DURATION) {
                rollAnimationFrame = (rollAnimationFrame + 1) % 6;
                rollAnimationTick = 0;
            }
        } else {
            rollAnimationTick = 0;
            rollAnimationFrame = 0;
        }
    }

    // --- PHYSICS ENGINE ---
    private void updatePhysics() {
        boolean wasAirborne = isAirborne;
        if (isDashing) {
            velX = facingDirection * DASH_SPEED; 
        } else if (selectedCharacter.getId() == 3) {
            if (velX > 0) velX = 10; 
            if (velX < 0) velX = -10;
        }

        if (isDashing) velY = 0;
        else velY += GRAVITY;
        if (velY > 0) isAirborne = true;

        playerX += velX;
        playerY += velY;

        Rectangle playerRect = new Rectangle(playerX, playerY, playerWidth, playerHeight);
        
        for (Rectangle rect : platforms) {
            // Cull off-screen objects
            if (rect.x > playerX + 100 || rect.x + rect.width < playerX - 100) {
                 if (rect.y > playerY + 100 || rect.y + rect.height < playerY - 100) continue;
            }

            if (playerRect.intersects(rect)) {
                if (velY > 0 && playerY + playerHeight - velY <= rect.y) {
                    playerY = rect.y - playerHeight;
                    velY = 0;
                    isAirborne = false;
                    if (wasAirborne) {
                        landingAnimationTimer = selectedCharacter.getId() == 2
                                ? JETT_LANDING_SPRITE_DURATION : LANDING_SPRITE_DURATION;
                    }
                    resetJumpAbilities(); 
                }
                else if (velY < 0 && playerY - velY >= rect.y + rect.height) {
                    playerY = rect.y + rect.height;
                    velY = 0;
                }
                else if (velX > 0 && playerX + playerWidth - velX <= rect.x) {
                    playerX = rect.x - playerWidth;
                    if(isDashing) isDashing = false;
                }
                else if (velX < 0 && playerX - velX >= rect.x + rect.width) {
                    playerX = rect.x + rect.width;
                    if(isDashing) isDashing = false;
                }
            }
        }
    }

    private void updateRain() {
        if (currentMapId != 11) return;

        // Initialize rain object pool if empty
        if (rainDrops.isEmpty()) {
            for(int i = 0; i < 10; i++) {
                 rainDrops.add(new Rectangle(
                    playerX - 400 + visualRandom.nextInt(900), 
                    playerY - 600 - visualRandom.nextInt(800), 
                    28, 34
                ));
            }
        }

        for (Rectangle drop : rainDrops) {
            drop.y += 8; 
            // Teleport to top when it falls off screen
            if (drop.y > playerY + 500) {
                drop.y = (int)camY - 100 - visualRandom.nextInt(200);
                drop.x = (int)camX + visualRandom.nextInt(800);
            }
        }
    }

    private void updateCooldowns() {
        if (isDashing) { dashTimer--; if (dashTimer <= 0) isDashing = false; }
        if (!canDash && dashCooldownTimer > 0) {
            dashCooldownTimer--;
            if (dashCooldownTimer == 0) canDash = true;
        }
        if (isGhostMode) { ghostTimer--; if (ghostTimer <= 0) isGhostMode = false; }
        if (jettDashSpriteTimer > 0) jettDashSpriteTimer--;
        if (jumpWindTimer > 0) jumpWindTimer--;
        if (landingAnimationTimer > 0) landingAnimationTimer--;
    }

    private void updateCamera() {
        double targetCamX = playerX - 300;
        if (targetCamX < 0) targetCamX = 0;
        camX += (targetCamX - camX) * 0.1; 

        double targetCamY = playerY - 300;
        if (targetCamY > 0) targetCamY = 0; 
        camY += (targetCamY - camY) * 0.1;
    }

    private void resetJumpAbilities() {
        canDoubleJump = true; canGhost = true;
    }

    private void checkWinCondition() {
        if (new Rectangle(playerX, playerY, playerWidth, playerHeight).intersects(goalRect)) {
            currentState = GameState.WIN;
        }
    }

    private void checkDeath() {
        if (playerY > 2000) currentState = GameState.GAME_OVER; 
        if (!isGhostMode) {
            for (Rectangle enemy : enemies) {
                if (enemy.x > playerX + 100 || enemy.x + enemy.width < playerX - 100) continue;
                if (new Rectangle(playerX, playerY, playerWidth, playerHeight).intersects(enemy)) currentState = GameState.GAME_OVER;
            }
            if (currentMapId == 11) {
                for (Rectangle drop : rainDrops) {
                    if (new Rectangle(playerX, playerY, playerWidth, playerHeight).intersects(drop)) currentState = GameState.GAME_OVER;
                }
            }
        }
    }

    // --- INPUT HANDLING ---
    @Override
    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        Point click = e.getPoint();
        if (audioSettingsUI.isSettingsButtonClicked(click)) {
            audioSettingsOpen = !audioSettingsOpen;
            audioSettingsUI.endSliderDrag();
            if (audioSettingsOpen) updateHoveredCharacter(new Point(-1, -1));
            repaint();
            return;
        }
        if (audioSettingsOpen) {
            if (audioSettingsUI.isCloseButtonClicked(click)) {
                audioSettingsOpen = false;
                audioSettingsUI.endSliderDrag();
            } else {
                try {
                    audioSettingsUI.beginSliderDrag(click, gameAudio);
                } catch (java.io.IOException exception) {
                    showAudioPreviewError(exception);
                }
            }
            repaint();
            return;
        }
        if (currentState == GameState.START_MENU) {
            if (startMenuUI.isStartClicked(click)) currentState = GameState.CHAR_SELECT;
        }
        else if (currentState == GameState.CHAR_SELECT) {
            if (characterSelectionUI.isSkipClicked(click)) {
                fadeOutFakerPreview();
                selectedCharacter = CharacterFactory.create(1);
                currentState = GameState.MAP_SELECT;
                return;
            }
            int characterId = characterSelectionUI.selectCharacter(click);
            if (characterId != -1) {
                fadeOutFakerPreview();
                selectedCharacter = CharacterFactory.create(characterId);
                currentState = GameState.MAP_SELECT;
            }
        } 
        else if (currentState == GameState.MAP_SELECT) {
            int levelId = levelSelectionUI.getLevelAt(click);
            if (levelId != -1) {
                loadMap(levelId);
                currentState = GameState.PLAYING;
            }
        }
        else if (currentState == GameState.PLAYING) {
            if (changeCharBtn.contains(click)) currentState = GameState.CHAR_SELECT;
        }
        else if (currentState == GameState.GAME_OVER || currentState == GameState.WIN) {
            if (retryBtn.contains(click)) { loadMap(currentMapId); currentState = GameState.PLAYING; }
            if (menuBtn.contains(click)) currentState = GameState.MAP_SELECT;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (audioSettingsOpen) return;
        int key = e.getKeyCode();
        if (currentState == GameState.PLAYING) {
            int speed = selectedCharacter.getMoveSpeed();
            if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) { velX = -speed; facingDirection = -1; }
            if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) { velX = speed; facingDirection = 1; }
            if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_W || key == KeyEvent.VK_UP) {
                if (velY == 0 && !isAirborne) {
                    velY = JUMP_STRENGTH;
                    isAirborne = true;
                    if (selectedCharacter.getId() <= 2) jumpWindTimer = JUMP_WIND_DURATION;
                }
                else if (selectedCharacter.canDoubleJump() && canDoubleJump) {
                    velY = JUMP_STRENGTH;
                    isAirborne = true;
                    canDoubleJump = false;
                    if (selectedCharacter.getId() <= 2) jumpWindTimer = JUMP_WIND_DURATION;
                }
            }
            if (key == KeyEvent.VK_SHIFT) {
                if (selectedCharacter.canDash() && canDash && !isDashing) {
                    isDashing = true;
                    canDash = false;
                    dashTimer = DASH_DURATION;
                    jettDashSpriteTimer = DASH_DURATION + JETT_DASH_SPRITE_LINGER;
                    dashCooldownTimer = DASH_COOLDOWN_DURATION;
                    if (velX == 0) velX = facingDirection * DASH_SPEED;
                }
                if (selectedCharacter.canUseGhostMode() && canGhost && !isGhostMode) { isGhostMode = true; canGhost = false; ghostTimer = GHOST_DURATION; }
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        if (currentState == GameState.PLAYING && !isDashing) {
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_A || key == KeyEvent.VK_D) velX = 0;
        }
    }
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) { audioSettingsUI.endSliderDrag(); }
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {
        if (!audioSettingsOpen) updateHoveredCharacter(e.getPoint());
    }
    @Override public void mouseDragged(MouseEvent e) {
        if (audioSettingsOpen) {
            try {
                audioSettingsUI.dragSlider(e.getPoint(), gameAudio);
            } catch (java.io.IOException exception) {
                showAudioPreviewError(exception);
            }
            repaint();
        } else {
            updateHoveredCharacter(e.getPoint());
        }
    }
    @Override public void mouseMoved(MouseEvent e) {
        if (!audioSettingsOpen) updateHoveredCharacter(e.getPoint());
    }
    @Override public void keyTyped(KeyEvent e) {}

    private void updateHoveredCharacter(Point point) {
        Point selectionPoint = currentState == GameState.CHAR_SELECT ? point : new Point(-1, -1);
        if (characterSelectionUI.updateHoveredCharacter(selectionPoint)) {
            if (currentState == GameState.CHAR_SELECT
                    && characterSelectionUI.getHoveredCharacterId() == 1) {
                try {
                    gameAudio.playFakerPreview();
                } catch (java.io.IOException exception) {
                    showAudioPreviewError(exception);
                }
            } else if (currentState == GameState.CHAR_SELECT) {
                fadeOutFakerPreview();
            }
            repaint();
        }
    }

    private void fadeOutFakerPreview() {
        try {
            gameAudio.fadeOutFakerPreview();
        } catch (java.io.IOException exception) {
            showAudioPreviewError(exception);
        }
    }

    private void showAudioPreviewError(Exception exception) {
        if (audioPreviewErrorShown) return;
        audioPreviewErrorShown = true;
        JOptionPane.showMessageDialog(this,
                "Faker music preview could not be played.\n" + exception.getMessage(),
                "Audio playback unavailable", JOptionPane.ERROR_MESSAGE);
    }

    // --- RENDERING ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (currentState == GameState.START_MENU) startMenuUI.draw(g2d);
        else if (currentState == GameState.CHAR_SELECT) characterSelectionUI.draw(g2d);
        else if (currentState == GameState.MAP_SELECT) levelSelectionUI.draw(g2d);
        else if (currentState == GameState.PLAYING) drawGame(g2d);
        else if (currentState == GameState.WIN) drawWinScreen(g2d);
        else if (currentState == GameState.GAME_OVER) drawGameOverScreen(g2d);
        audioSettingsUI.drawSettingsButton(g2d);
        if (audioSettingsOpen) audioSettingsUI.drawPanel(g2d, gameAudio);
    }

    private void drawSprite(Graphics2D graphics, BufferedImage sprite, int x, int y,
            int width, int height, int direction, int verticalOffset) {
        Graphics2D spriteGraphics = (Graphics2D) graphics.create();
        spriteGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double scale = Math.min(width / (double) sprite.getWidth(), height / (double) sprite.getHeight());
        int drawWidth = (int) Math.round(sprite.getWidth() * scale);
        int drawHeight = (int) Math.round(sprite.getHeight() * scale);
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + height - drawHeight + verticalOffset;
        spriteGraphics.translate(drawX + (direction < 0 ? drawWidth : 0), drawY);
        if (direction < 0) spriteGraphics.scale(-1, 1);
        spriteGraphics.drawImage(sprite, 0, 0, drawWidth, drawHeight, null);
        spriteGraphics.dispose();
    }

    private void drawFakerWheelRotation(Graphics2D graphics, int x, int y, int width, int height,
            int direction, int frame, int tick) {
        int centerX = x + (direction < 0 ? width * 77 / 100 : width * 23 / 100);
        int centerY = y + height * 71 / 100;
        int radius = width * 24 / 100;
        Graphics2D wheelGraphics = (Graphics2D) graphics.create();
        wheelGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        wheelGraphics.setColor(new Color(12, 12, 14));
        wheelGraphics.fillOval(centerX - radius + 2, centerY - radius + 2,
                (radius - 2) * 2, (radius - 2) * 2);
        wheelGraphics.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        double framePosition = frame + tick / (double) ROLL_ANIMATION_FRAME_DURATION;
        double rotation = Math.PI * 2 * framePosition / 6;
        for (int spoke = 0; spoke < 8; spoke++) {
            double angle = rotation + Math.PI * 2 * spoke / 8;
            int endX = centerX + (int) Math.round(Math.cos(angle) * (radius - 3));
            int endY = centerY + (int) Math.round(Math.sin(angle) * (radius - 3));
            wheelGraphics.setColor(spoke % 2 == 0
                    ? new Color(205, 55, 45) : new Color(180, 185, 190));
            wheelGraphics.drawLine(centerX, centerY, endX, endY);
        }
        wheelGraphics.setColor(new Color(205, 205, 205));
        wheelGraphics.fillOval(centerX - 2, centerY - 2, 4, 4);
        wheelGraphics.dispose();
    }

    private void drawRotatedSprite(Graphics2D graphics, BufferedImage sprite, int centerX, int centerY,
            int width, int height, double rotation) {
        Graphics2D rotatedGraphics = (Graphics2D) graphics.create();
        rotatedGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double scale = Math.min(width / (double) sprite.getWidth(), height / (double) sprite.getHeight());
        int drawWidth = (int) Math.round(sprite.getWidth() * scale);
        int drawHeight = (int) Math.round(sprite.getHeight() * scale);
        rotatedGraphics.translate(centerX, centerY);
        rotatedGraphics.rotate(rotation);
        rotatedGraphics.drawImage(sprite, -drawWidth / 2, -drawHeight / 2, drawWidth, drawHeight, null);
        rotatedGraphics.dispose();
    }

    private void drawJettWindTrail(Graphics2D graphics) {
        if (WIND_SPRITE == null) return;
        Composite previousComposite = graphics.getComposite();
        float dashProgress = dashTimer / (float) DASH_DURATION;
        for (int i = 0; i < 3; i++) {
            float alpha = Math.max(0.12f, dashProgress * (0.62f - i * 0.16f));
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int trailX = playerX - facingDirection * (playerWidth + 8 + i * 20);
            int trailY = playerY + playerHeight / 3 + (i % 2 == 0 ? -5 : 5);
            drawSprite(graphics, WIND_SPRITE, trailX, trailY, 42, 34, -facingDirection, 0);
        }
        graphics.setComposite(previousComposite);
    }

    private void drawJumpWind(Graphics2D graphics) {
        if (WIND_SPRITE == null || jumpWindTimer <= 0) return;
        Composite previousComposite = graphics.getComposite();
        float alpha = jumpWindTimer / (float) JUMP_WIND_DURATION;
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        drawRotatedSprite(graphics, WIND_SPRITE, playerX + playerWidth / 2,
            playerY + playerHeight + 24, 48, 28, Math.PI / 2);
        graphics.setComposite(previousComposite);
    }

    private void drawFlashSpeedTrail(Graphics2D graphics, BufferedImage sprite) {
        Composite previousComposite = graphics.getComposite();
        for (int trail = 3; trail > 0; trail--) {
            float alpha = 0.1f + (3 - trail) * 0.08f;
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int trailX = playerX - facingDirection * trail * 13;
            int trailY = playerY + (trail % 2 == 0 ? 3 : 0);
            if (sprite == null) {
                graphics.setColor(selectedCharacter.getColor());
                graphics.fillRoundRect(trailX, trailY, playerWidth, playerHeight, 12, 12);
            } else {
                drawSprite(graphics, sprite, trailX, trailY, playerWidth, playerHeight, facingDirection, 0);
            }
        }
        graphics.setComposite(previousComposite);
    }

    private void drawGojoPhaseAura(Graphics2D graphics) {
        Composite previousComposite = graphics.getComposite();
        for (int ring = 0; ring < 3; ring++) {
            float alpha = 0.12f + ring * 0.06f;
            graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            graphics.setColor(selectedCharacter.getColor());
            int inset = 8 - ring * 3;
            graphics.setStroke(new BasicStroke(3 - ring / 2));
            graphics.drawOval(playerX - inset, playerY - inset, playerWidth + inset * 2,
                    playerHeight + inset * 2);
        }
        graphics.setComposite(previousComposite);
    }

    private void drawGame(Graphics2D g2d) {
        g2d.translate(-camX, -camY);

        boolean jettFallingOutOfMap = selectedCharacter.getId() == 2 && velY > 0
                && playerY + playerHeight >= camY + WINDOW_HEIGHT;
        boolean showJettDashSprite = selectedCharacter.getId() == 2 && jettDashSpriteTimer > 0
            && !jettFallingOutOfMap
            && (isDashing || (velY == 0 && landingAnimationTimer == 0));
        BufferedImage sprite = showJettDashSprite ? selectedCharacter.getDashSprite() : null;
        if (sprite == null) {
            if (velY < 0 || (isAirborne && velY == 0)) sprite = selectedCharacter.getSprite(true);
            else if (velY > 0 && selectedCharacter.getId() == 2 && !jettFallingOutOfMap) {
                sprite = selectedCharacter.getSprite(true);
            }
            else if (velY > 0) sprite = selectedCharacter.getFallingSprite();
            else if (landingAnimationTimer > 0) sprite = selectedCharacter.getLandingSprite();
            else if (velX != 0) sprite = selectedCharacter.getRollingSprite(rollAnimationFrame);
            else sprite = selectedCharacter.getSprite(false);
        }
        if (isGhostMode) drawGojoPhaseAura(g2d);
        if (selectedCharacter.hasSpeedTrail() && velX != 0 && velY == 0) {
            drawFlashSpeedTrail(g2d, sprite);
        }
        if (isDashing && selectedCharacter.getId() == 2) drawJettWindTrail(g2d);
        if (selectedCharacter.getId() <= 2) drawJumpWind(g2d);
        Composite previousComposite = g2d.getComposite();
        if (isGhostMode) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        }
        int spriteWidth = selectedCharacter.getId() <= 2
                ? LARGE_CHARACTER_SPRITE_WIDTH : playerWidth;
        int spriteHeight = selectedCharacter.getId() <= 2
                ? LARGE_CHARACTER_SPRITE_HEIGHT : playerHeight;
        int spriteX = playerX - (spriteWidth - playerWidth) / 2;
        int spriteY = playerY - (spriteHeight - playerHeight);
        if (sprite != null) {
            int bounce = selectedCharacter.getId() != 1 && velX != 0 && velY == 0
                    && rollAnimationFrame % 2 == 1 ? 2 : 0;
            drawSprite(g2d, sprite, spriteX, spriteY,
                    spriteWidth, spriteHeight, facingDirection, -bounce);
            if (selectedCharacter.getId() == 1 && velX != 0 && velY == 0
                    && !isAirborne && landingAnimationTimer == 0) {
                drawFakerWheelRotation(g2d, spriteX, spriteY, spriteWidth, spriteHeight,
                        facingDirection, rollAnimationFrame, rollAnimationTick);
            }
        } else {
            g2d.setColor(selectedCharacter.getColor());
            g2d.fillRect(spriteX, spriteY, spriteWidth, spriteHeight);
        }
        g2d.setComposite(previousComposite);

        g2d.setColor(Color.LIGHT_GRAY);
        for (Rectangle rect : platforms) {
            if (rect.x + rect.width < camX || rect.x > camX + WINDOW_WIDTH + 100) continue;
            g2d.fillRect(rect.x, rect.y, rect.width, rect.height);
        }

        g2d.setColor(Color.RED);
        for (Rectangle rect : enemies) {
             if (rect.x + rect.width < camX || rect.x > camX + WINDOW_WIDTH + 100) continue; 
            g2d.fillRect(rect.x, rect.y, rect.width, rect.height);
        }
        
        g2d.setColor(Color.GREEN); g2d.fillRect(goalRect.x, goalRect.y, goalRect.width, goalRect.height);

        if(currentLevel.hasRainHazard()) {
            for (Rectangle r : rainDrops) {
                if (r.x + r.width < camX || r.x > camX + WINDOW_WIDTH) continue;
                g2d.setColor(new Color(255, 215, 0)); 
                g2d.fillRect(r.x + 4, r.y + r.height - 6, r.width - 8, 6);
                g2d.fillRect(r.x + 10, r.y + r.height - 12, 8, 6);
                g2d.fillArc(r.x, r.y, r.width, r.height - 10, 0, -180);
            }
        }

        g2d.translate(camX, camY); 
        g2d.setColor(new Color(50, 50, 50)); g2d.fill(changeCharBtn); g2d.setColor(Color.WHITE); g2d.draw(changeCharBtn);
        g2d.setFont(new Font("Arial", Font.BOLD, 12)); g2d.drawString("CLICK TO CHANGE CHARACTER", changeCharBtn.x + 10, changeCharBtn.y + 20);
        g2d.drawString("Map: " + mapName, 20, 30);
        if(selectedCharacter.canDash()) {
            g2d.setColor(canDash ? Color.GREEN : Color.RED);
            int cooldownSeconds = (dashCooldownTimer + FPS - 1) / FPS;
            g2d.drawString("Dash: " + (canDash ? "READY" : cooldownSeconds + "s"), 20, 50);
        }
        else if(selectedCharacter.canUseGhostMode()) { g2d.setColor(canGhost ? Color.GREEN : (isGhostMode ? Color.MAGENTA : Color.RED)); g2d.drawString("Phase: " + (canGhost ? "READY" : (isGhostMode ? "ACTIVE" : "USED")), 20, 50); }
    }

    private void drawWinScreen(Graphics2D g) {
        g.setColor(Color.GREEN); g.setFont(new Font("Arial", Font.BOLD, 40)); centerText(g, "LEVEL COMPLETE!", 200); drawMenuButtons(g);
    }
    
    private void drawGameOverScreen(Graphics2D g) {
        g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 40)); centerText(g, deathMessage, 200); drawMenuButtons(g);
    }
    
    private void drawMenuButtons(Graphics2D g) {
        g.setColor(new Color(50, 50, 50)); g.fill(retryBtn); g.setColor(Color.WHITE); g.setStroke(new BasicStroke(2)); g.draw(retryBtn);
        g.setFont(new Font("Arial", Font.BOLD, 20)); g.drawString("RETRY LEVEL", retryBtn.x + 80, retryBtn.y + 32);
        g.setColor(new Color(50, 50, 50)); g.fill(menuBtn); g.setColor(Color.WHITE); g.draw(menuBtn);
        g.drawString("MAIN MENU", menuBtn.x + 90, menuBtn.y + 32);
    }
    
    private void centerText(Graphics g, String text, int y) {
        FontMetrics fm = g.getFontMetrics(); g.drawString(text, (WINDOW_WIDTH - fm.stringWidth(text)) / 2, y);
    }

    private void loadMap(int mapId) {
        rainDrops.clear();
        playerX = 50; playerY = 400; camX = 0; camY = 0;
        velX = 0; velY = 0;
        isAirborne = false;
        resetJumpAbilities(); isGhostMode = false; isDashing = false;
        canDash = true; dashCooldownTimer = 0; jettDashSpriteTimer = 0; jumpWindTimer = 0;
        landingAnimationTimer = 0; rollAnimationTick = 0; rollAnimationFrame = 0;
        currentMapId = mapId; deathMessage = "YOU DIED"; 
        currentLevel = LevelFactory.create(mapId);
        platforms = currentLevel.getPlatforms();
        enemies = currentLevel.getEnemies();
        goalRect = currentLevel.getGoal();
        mapName = currentLevel.getName();
        if (currentLevel.hasRainHazard()) deathMessage = "YOU ARE NOOB! TRY AGAIN";
    }
}