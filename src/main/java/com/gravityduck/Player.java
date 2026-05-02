package com.gravityduck;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class Player {
    private boolean isSolid(int tile) {
        return tile == Utils.CL_TILE_WALL || tile == Utils.CL_TILE_TRAP;
    }

    private float s_x, s_y, x, y, vx = 0, vy = 0;
    private float dest_x, dest_y;
    private int s_Gra = 2, dest_Gra = 0;
    private int input_type_left = -1, input_type_right = -1;
    private int input_type_down = -1, input_type_up = -1;
    private boolean on_ground = false;
    private int currentFrame = 0, frameDelay = 0;
    private boolean isPick = false;
    private int frameX = 1;
    private int frameMove = 0;
    private int fallDistance = 0;
    private int isTrap = 0;
    private boolean isPicked = false;
    private boolean gravityInverted = false;
    private boolean canTouch = false;
    private boolean canInv = false;
    private float GRAVITY = 0.38f;
    private boolean isFallingTrap = false;
    private boolean died = false;
    private int lastFrameTime = 0;

    private AudioPlayer audio;
    
    // Images
    public BufferedImage[][][] Img_Player_Spawn = new BufferedImage[4][2][8];
    public BufferedImage[][][] Img_Player_Run = new BufferedImage[4][2][6];
    public BufferedImage[][] Img_Player_Stand = new BufferedImage[4][2];
    public BufferedImage Img_Player_Death;

    public Player(AudioPlayer audio) {
        this.audio = audio;
    }

    public void init(int xx, int yy, int Gra) {
        s_x = xx;
        s_y = yy;
        x = xx;
        y = yy;
        s_Gra = Gra;
    }

    public boolean checkPicked() { return isPick; }
    public int getGravity() { return s_Gra; }
    public float[] getPos() { return new float[]{s_x, s_y}; }
    public boolean checkLive() { return !died; }
    public boolean checkTouch() { return canTouch; }
    public boolean checkInv() { return canInv; }
    public boolean checkPickedSuccess() { return isPicked; }
    public void setPickedSuccess() { isPicked = true; }
    public void setPicked(boolean value) { isPick = value; }
    public void updateGravity(int value) { s_Gra = value; }
    public void updateTouch(boolean value) { canTouch = value; }
    public void updateInv(boolean value) { canInv = value; }
    
    public void kill() { died = true; }
    
    public void importEgg(float x, float y, int destGra) {
        dest_x = x;
        dest_y = y;
        dest_Gra = destGra;
    }

    public void reset() {
        s_x = x;
        s_y = y;
        frameMove = 0;
        frameX = 1;
        isFallingTrap = false;
        fallDistance = 0;
        currentFrame = 0;
        s_Gra = 2;
        frameDelay = 0;
        vx = 0;
        vy = 0;
        gravityInverted = false;
        GRAVITY = 0.38f;
        input_type_left = -1;
        input_type_right = -1;
        input_type_up = -1;
        input_type_down = -1;
        on_ground = false;
        isPicked = false;
        died = false;
        isPick = false;
    }

    public void doPlayer() {
        if (s_Gra == 2) { 
            vx = 0;
            vy += GRAVITY;
            if (vy > Utils.MAX_VELOCITY) vy = Utils.MAX_VELOCITY;
            if (input_type_left == 1) vx -= Utils.PLAYER_SPEED;
            else if (input_type_right == 1) vx += Utils.PLAYER_SPEED;
        } else if (s_Gra == 0) { 
            vx = 0;
            vy -= GRAVITY;
            if (vy < -Utils.MAX_VELOCITY) vy = -Utils.MAX_VELOCITY;
            if (input_type_left == 1) vx -= Utils.PLAYER_SPEED;
            else if (input_type_right == 1) vx += Utils.PLAYER_SPEED;
        } else if (s_Gra == 3) { 
            vy = 0;
            vx += GRAVITY;
            if (vx > Utils.MAX_VELOCITY) vx = Utils.MAX_VELOCITY;
            if (input_type_up == 1) vy -= Utils.PLAYER_SPEED;     
            else if (input_type_down == 1) vy += Utils.PLAYER_SPEED; 
        } else if (s_Gra == 1) { 
            vy = 0;
            vx -= GRAVITY;
            if (vx < -Utils.MAX_VELOCITY) vx = -Utils.MAX_VELOCITY;
            if (input_type_up == 1) vy -= Utils.PLAYER_SPEED;
            else if (input_type_down == 1) vy += Utils.PLAYER_SPEED;
        }
        checkCollision();
    }

    private void checkCollision() {
        int TILE_SIZE = Utils.TILE_SIZE;
        int PLAYER_SIZE = Utils.PLAYER_SIZE;
        int[][] Mapp = Utils.Mapp;
        
        int x1 = (int) (s_x + vx) / TILE_SIZE;
        int x2 = (int) (s_x + vx + PLAYER_SIZE - 1) / TILE_SIZE;
        int y1 = (int) s_y / TILE_SIZE;
        int y2 = (int) (s_y + PLAYER_SIZE - 1) / TILE_SIZE;
        int y1_p = (int) (s_y + 4) / TILE_SIZE;
        int x1_p = (int) (s_x + vx + 4) / TILE_SIZE;
        int x2_p = (int) (s_x + vx + PLAYER_SIZE / 2 + 4) / TILE_SIZE;
        int y2_p = (int) (s_y + PLAYER_SIZE / 2 + 4) / TILE_SIZE;

        if (isFallingTrap) {
            int fallSpeed = 4;
            if (fallDistance == 0 && audio != null) {
                audio.playOneTime("dead");
            }
            if (gravityInverted && fallDistance < 16 && (isTrap == 6 || isTrap == 7)) {
                s_y -= fallSpeed;
                fallDistance += fallSpeed;
            } else if (fallDistance < 16 && (s_Gra == 3 || s_Gra == 2) && (isTrap == 6 || isTrap == 7)) {
                s_y += fallSpeed;
                fallDistance += fallSpeed;
            } else if (fallDistance < 16 && (isTrap == 3 || isTrap == 4)) {
                s_x -= fallSpeed;
                fallDistance += fallSpeed;
            } else if (fallDistance < 16 && isTrap == 9) {
                s_x += fallSpeed;
                fallDistance += fallSpeed;
            } else {
                gravityInverted = false;
                died = true;
            }
            return;
        }

        if (s_x + 32 > Utils.WIDTH || s_y + 32 > Utils.HEIGHT || s_x < 0 || s_y < 0) {
            isFallingTrap = true;
            isTrap = 3;
        }

        if (x2 >= 0 && x2 < Utils.MAX_X && y1 >= 0 && y1 < Utils.MAX_Y) {
            if (Mapp[y1][x2] == Utils.CL_TILE_DEST && ((s_Gra == dest_Gra) || (s_Gra == 1 && dest_Gra == 3) || (s_Gra == 3 && dest_Gra == 1))) {
                isPick = true;
            }
        }

        if (x1 >= 0 && x2 < Utils.MAX_X_NO_PADDING && y1 >= 0 && y2 < Utils.MAX_Y_NO_PADDING) {
            if (vx > 0 && (isSolid(Mapp[y1_p][x2]) || isSolid(Mapp[y2_p][x2]))) {
                canInv = true;
                canTouch = true;
                s_x = x2 * TILE_SIZE - PLAYER_SIZE;
                vx = 0;
                if (Mapp[y1_p][x2_p] == Utils.CL_TILE_TRAP || Mapp[y2_p][x2_p] == Utils.CL_TILE_TRAP || (Mapp[y1_p][x2] == Utils.CL_TILE_TRAP && Mapp[y2_p][x2] == Utils.CL_TILE_TRAP)) {
                    isFallingTrap = true;
                    isTrap = 9;
                }
            } else if (vx < 0 && (isSolid(Mapp[y1][x1]) || isSolid(Mapp[y2][x1]))) {
                canInv = true;
                canTouch = true;
                s_x = (x1 + 1) * TILE_SIZE;
                vx = 0;
                int newx1_p = (int) (s_x + vx + 2) / TILE_SIZE;
                if (Mapp[y2_p][x1] == Utils.CL_TILE_TRAP && Mapp[y1_p][x1] == Utils.CL_TILE_TRAP) {
                    isFallingTrap = true;
                    isTrap = 3;
                }
                if (Mapp[y1][x1_p] == Utils.CL_TILE_TRAP) {
                    isFallingTrap = true;
                    isTrap = 3;
                }
                if (Mapp[y2][x1_p] == Utils.CL_TILE_TRAP) {
                    isFallingTrap = true;
                    isTrap = 4;
                }
            }
        }

        x1 = (int) s_x / TILE_SIZE;
        x2 = (int) (s_x + PLAYER_SIZE - 1) / TILE_SIZE;
        y1 = (int) (s_y + vy) / TILE_SIZE;
        y2 = (int) (s_y + vy + PLAYER_SIZE + 1) / TILE_SIZE;
        x2_p = (int) (s_x + PLAYER_SIZE / 2 + 5) / TILE_SIZE;
        y2_p = (int) (s_y + vy + PLAYER_SIZE) / TILE_SIZE;
        y1_p = (int) (s_y + vy - 1) / TILE_SIZE;
        x1_p = (int) (s_x + 4) / TILE_SIZE;

        if (x2 >= 0 && x2 < Utils.MAX_X && y1 >= 0 && y1 < Utils.MAX_Y) {
            if (Mapp[y1][x2] == Utils.CL_TILE_DEST && ((s_Gra == dest_Gra) || (s_Gra == 1 && dest_Gra == 3) || (s_Gra == 3 && dest_Gra == 1))) {
                isPick = true;
            }
        }

        if (x1 >= 0 && x2 < Utils.MAX_X_NO_PADDING && y1 >= 0 && y2 < Utils.MAX_Y_NO_PADDING) {
            if (vy > 0 && (isSolid(Mapp[y2][x1]) || isSolid(Mapp[y2][x2]))) {
                canInv = true;
                canTouch = true;
                s_y = y2 * TILE_SIZE - PLAYER_SIZE;
                vy = 0;
                on_ground = true;
                if (Mapp[y2_p][x2_p] == Utils.CL_TILE_TRAP) {
                    isFallingTrap = true;
                    isTrap = 6;
                }
            } else if (vy < 0 && (isSolid(Mapp[y1][x1]) || isSolid(Mapp[y1][x2]))) {
                canInv = true;
                canTouch = true;
                s_y = (y1 + 1) * TILE_SIZE;
                vy = 0;
                if (Mapp[y1_p][x1_p] == Utils.CL_TILE_TRAP && Mapp[y1_p][x2_p] == Utils.CL_TILE_TRAP) {
                    isFallingTrap = true;
                    isTrap = 7;
                }
            } else {
                on_ground = false;
            }
        }

        s_x += vx;
        s_y += vy;

        if (isPick && audio != null) {
            audio.playOneTime("pick");
        }
    }

    public void handleKeyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            input_type_left = 0;
            input_type_up = 0;
            input_type_down = 0;
            input_type_right = 1;
            frameX = 1;
        } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            input_type_left = 1;
            input_type_right = 0;
            input_type_up = 0;
            input_type_down = 0;
            frameX = 0;
        } else if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            input_type_left = 0;
            input_type_right = 0;
            input_type_up = 1;
            input_type_down = 0;
            frameX = 0;
        } else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            input_type_left = 0;
            input_type_right = 0;
            input_type_up = 0;
            input_type_down = 1;
            frameX = 1;
        } else if (key == KeyEvent.VK_SPACE) {
            if (canInv) {
                if (s_Gra == 2) s_Gra = 0;
                else if (s_Gra == 1) s_Gra = 3;
                else if (s_Gra == 0) s_Gra = 2;
                else if (s_Gra == 3) s_Gra = 1;
                
                if (audio != null) audio.playOneTime("fly");
                canInv = false;
            }
        }
    }

    public void handleKeyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            input_type_right = 0;
            vx = 0;
            frameMove = 0;
        } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            input_type_left = 0;
            frameMove = 0;
            vx = 0;
        } else if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            input_type_up = 0;
            frameMove = 0;
            vy = 0;
        } else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            input_type_down = 0;
            frameMove = 0;
            vy = 0;
        }
    }

    public void showPlayer(Graphics2D g2d) {
        long currentTime = System.currentTimeMillis();
        boolean isMoving = (input_type_left == 1 || input_type_right == 1 || input_type_up == 1 || input_type_down == 1);
        int FRAME_DELAY_MOVE = 40;
        
        if (isMoving) {
            if (currentTime - lastFrameTime > FRAME_DELAY_MOVE) {
                frameMove = (frameMove + 1) % 7;
                lastFrameTime = (int) currentTime;
            }
        } else {
            frameMove = 0;
        }

        if (died) {
            if (Img_Player_Death != null) {
                g2d.drawImage(Img_Player_Death, (int) s_x, (int) s_y, 32, 32, null);
            }
        } else {
            if (frameMove == 0) {
                if (Img_Player_Spawn[s_Gra][frameX][7] != null) {
                    g2d.drawImage(Img_Player_Spawn[s_Gra][frameX][7], (int) s_x, (int) s_y, 32, 32, null);
                }
            } else {
                if (Img_Player_Run[s_Gra][frameX][frameMove > 0 ? frameMove - 1 : 0] != null) {
                    g2d.drawImage(Img_Player_Run[s_Gra][frameX][frameMove > 0 ? frameMove - 1 : 0], (int) s_x, (int) s_y, 32, 32, null);
                }
            }
        }
    }

    public void update() {
        if (Utils.isSpawning) {
            frameDelay++;
            if (frameDelay >= 4) {
                currentFrame++;
                frameDelay = 0;
                if (currentFrame > 6) {
                    Utils.isSpawning = false;
                }
            }
        }
    }

    public void loadPlayer(Graphics2D g2d) {
        if (!Utils.isSpawning) return;
        if (currentFrame < 8 && Img_Player_Spawn[s_Gra][frameX][currentFrame] != null) {
            g2d.drawImage(Img_Player_Spawn[s_Gra][frameX][currentFrame], (int) s_x, (int) s_y, 32, 32, null);
        }
    }

    public void hidePlayer(Graphics2D g2d) {
        if (!Utils.isSpawning) return;
        int frame = 5 - currentFrame;
        if (frame >= 0 && frame < 8 && Img_Player_Spawn[s_Gra][frameX][frame] != null) {
            g2d.drawImage(Img_Player_Spawn[s_Gra][frameX][frame], (int) s_x, (int) s_y, 32, 32, null);
        }
    }
}
